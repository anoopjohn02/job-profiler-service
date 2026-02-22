package org.job.profile.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.util.Strings;
import org.job.profile.model.CompanyDto;
import org.smart.apply.model.CompanyFilter;
import org.job.profile.model.LoggedInUser;
import org.job.profile.service.CompanyService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/companies")
@Tag(name = "Company API", description = "Company endpoints")
public class CompanyController {

    private final CompanyService companyService;

    @Operation(
            summary = "Get all companies",
            description = "Returns all companies in inserted order"
    )
    @GetMapping
    public Page<CompanyDto> getAllCompanies(
            @AuthenticationPrincipal LoggedInUser user,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) Boolean ready,
            @RequestParam(required = false) Boolean favourite,
            @PageableDefault(page = 0, size = 100, sort = "createdAt",
                    direction = Sort.Direction.DESC) Pageable pageable) {
        return companyService.getAll(pageable,
                new CompanyFilter(Strings.isBlank(search) ? "":search, active, ready, favourite),
                user.getId());
    }

    @Operation(
            summary = "Get one company",
            description = "Returns one company. Provide the company id."
    )
    @GetMapping("/{companyId}")
    public CompanyDto getOneCompany(
            @PathVariable String companyId,
            @AuthenticationPrincipal LoggedInUser user) {
        return companyService.getCompany(companyId, user.getId());
    }

    @Operation(
            summary = "Create a company",
            description = "Create one company. Only company admin can create a company."
    )
    @PostMapping
    @PreAuthorize("hasRole('company-admin')")
    public CompanyDto saveCompany(
            @RequestBody @Valid CompanyDto companyDto,
            @AuthenticationPrincipal LoggedInUser user) {
        return companyService.createCompany(companyDto, user.getId());
    }

    @Operation(
            summary = "Update a company",
            description = "Update one company. Only company admin can update a company."
    )
    @PutMapping("/{companyId}")
    @PreAuthorize("hasRole('company-admin')")
    public CompanyDto updateCompany(
            @PathVariable String companyId,
            @RequestBody @Valid CompanyDto companyDto,
            @AuthenticationPrincipal LoggedInUser user) {
        return companyService.updateCompany(companyId, companyDto, user.getId());
    }

    @Operation(
            summary = "Add/remove favourite company",
            description = "Add or remove a company from favourite list (Toggle operation)"
    )
    @PatchMapping("/{companyId}/favourite")
    public CompanyDto updateFavouriteCompany(
            @PathVariable String companyId,
            @AuthenticationPrincipal LoggedInUser user) {
        return companyService.updateFavourite(companyId, user.getId());
    }
}
