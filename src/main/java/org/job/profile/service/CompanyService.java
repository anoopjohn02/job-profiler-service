package org.job.profile.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.job.profile.data.entities.Company;
import org.job.profile.data.entities.CompanyLinks;
import org.job.profile.data.entities.CompanyProjection;
import org.job.profile.data.entities.FavCompany;
import org.job.profile.data.entities.UserFavCompanyId;
import org.job.profile.data.repos.CompanyLinksRepo;
import org.job.profile.data.repos.CompanyRepo;
import org.job.profile.data.repos.FavCompanyRepo;
import org.job.profile.exceptions.ResourceNotFoundException;
import org.job.profile.model.CompanyDto;
import org.smart.apply.model.CompanyFilter;
import org.job.profile.model.CompanyLinksDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepo companyRepo;
    private final FavCompanyRepo favCompanyRepo;
    private final CompanyLinksRepo companyLinksRepo;

    private final UserService userService;

    @Transactional
    public CompanyDto createCompany(CompanyDto dto, String userId) {
        log.info("Creating company {}", dto.getName());
        CompanyLinks links = CompanyLinks.builder()
                .website(dto.getLinks().getWebsite())
                .twitter(dto.getLinks().getTwitter())
                .linkedin(dto.getLinks().getLinkedin())
                .instagram(dto.getLinks().getInstagram())
                .facebook(dto.getLinks().getFacebook())
                .jobsApi(dto.getLinks().getJobsApi())
                .careerUrl(dto.getLinks().getCareerUrl())
                .build();
        Company company = Company.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .countries(dto.getCountries())
                .active(dto.isActive())
                .ready(dto.isReady())
                .createdBy(UUID.fromString(userId))
                .modifiedBy(UUID.fromString(userId))
                .build();
        company = companyRepo.save(company);

        // Save company links
        links.setCompany(company);
        links = companyLinksRepo.save(links);
        company.setLinks(links);

        if (dto.isFavourite()) {
            addToFavourite(company, userId);
        }
        return toDto(company, userId);
    }

    @Transactional
    public CompanyDto updateCompany(String companyId, CompanyDto dto, String userId) {
        log.info("Updating company {} {}", companyId, dto.getName());
        Company company = getCompanyEntity(companyId);
        company.setName(dto.getName());
        company.setDescription(dto.getDescription());
        company.setCountries(dto.getCountries());
        company.setActive(dto.isActive());
        company.setReady(dto.isReady());
        company.setModifiedBy(UUID.fromString(userId));
        company.getLinks().setWebsite(dto.getLinks().getWebsite());
        company.getLinks().setTwitter(dto.getLinks().getTwitter());
        company.getLinks().setLinkedin(dto.getLinks().getLinkedin());
        company.getLinks().setInstagram(dto.getLinks().getInstagram());
        company.getLinks().setFacebook(dto.getLinks().getFacebook());
        company.getLinks().setJobsApi(dto.getLinks().getJobsApi());
        company.getLinks().setCareerUrl(dto.getLinks().getCareerUrl());

        boolean isFavExist = favCompanyRepo.existsByUserIdAndCompanyId(
                UUID.fromString(userId), UUID.fromString(companyId));
        if (dto.isFavourite() && !isFavExist) {
            addToFavourite(company, userId);
        } else if (!dto.isFavourite() && isFavExist) {
            removeFromFavourite(company, userId);
        }
        return toDto(companyRepo.save(company), userId);
    }

    public CompanyDto getCompany(String companyId, String userId) {
        log.info("Fetching company {}", companyId);
        return toDto(getCompanyEntity(companyId), userId);
    }

    public Page<CompanyDto> getAll(Pageable pageable, CompanyFilter filter, String userId) {
        log.info("Fetching all companies");
        return companyRepo.findBy(UUID.fromString(userId), filter.search(), filter.active(), filter.ready(), filter.favourite(), pageable)
                .map(this::toDto);
    }

    @Transactional
    public CompanyDto updateFavourite(String companyId, String userId) {
        log.info("Updating favourite company {}", companyId);
        Company company = getCompanyEntity(companyId);
        boolean isFavExist = favCompanyRepo.existsByUserIdAndCompanyId(
                UUID.fromString(userId), UUID.fromString(companyId));
        if (isFavExist) {
            removeFromFavourite(company, userId);
        } else {
            addToFavourite(company, userId);
        }
        return toDto(company, userId);
    }

    public Company getCompanyEntity(String companyId) {
        return companyRepo.findById(UUID.fromString(companyId))
                .orElseThrow(
                        () -> new ResourceNotFoundException(
                                String.format("Company with Id %s", companyId))
                );
    }

    private void addToFavourite(Company company, String userId) {
        log.info("Adding to favourite company: {}, user: {}", company.getId(), userId);
        FavCompany favCompany = getFavCompanyEntity(company, userId);
        favCompanyRepo.save(favCompany);
    }

    private void removeFromFavourite(Company company, String userId) {
        log.info("Removing from favourite company: {}, user: {}", company.getId(), userId);
        favCompanyRepo.deleteById(UserFavCompanyId.builder()
                        .companyId(company.getId())
                        .userId(UUID.fromString(userId))
                        .build());
    }

    private FavCompany getFavCompanyEntity(Company company, String userId) {
        return FavCompany.builder()
                .id(UserFavCompanyId.builder().build())
                .company(company)
                .user(userService.getUserEntity(userId))
                .build();
    }

    private CompanyDto toDto(Company company, String userId) {
        boolean isFav = favCompanyRepo.existsByUserIdAndCompanyId(UUID.fromString(userId), company.getId()); // todo N+1 problem
        return CompanyDto.builder()
                .id(company.getId())
                .name(company.getName())
                .description(company.getDescription())
                .countries(company.getCountries())
                .active(company.isActive())
                .ready(company.isReady())
                .favourite(isFav)
                .links(CompanyLinksDto.builder()
                        .website(company.getLinks().getWebsite())
                        .twitter(company.getLinks().getTwitter())
                        .linkedin(company.getLinks().getLinkedin())
                        .instagram(company.getLinks().getInstagram())
                        .facebook(company.getLinks().getFacebook())
                        .jobsApi(company.getLinks().getJobsApi())
                        .careerUrl(company.getLinks().getCareerUrl())
                        .build())
                .build();
    }

    private CompanyDto toDto(CompanyProjection company) {
        return CompanyDto.builder()
                .id(company.getId())
                .name(company.getName())
                .description(company.getDescription())
                .countries(company.getCountries())
                .active(company.isActive())
                .ready(company.isReady())
                .favourite(company.isFavourite())
                .links(CompanyLinksDto.builder()
                        .website(company.getWebsite())
                        .twitter(company.getTwitter())
                        .linkedin(company.getLinkedin())
                        .instagram(company.getInstagram())
                        .facebook(company.getFacebook())
                        .jobsApi(company.getJobsApi())
                        .careerUrl(company.getCareerUrl())
                        .build())
                .build();
    }

}
