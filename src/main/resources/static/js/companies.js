const BASE_URL = window.location.origin;
const API_ENDPOINT = BASE_URL + "/v1/companies";

class CompanyService {
    static async fetchCompanies(url) {
        try {
            const response = await AuthLite.authenticatedFetch(API_ENDPOINT + url);
            if (!response.ok) {
                throw new Error('Failed to fetch companies');
            }
            return await response.json();
        } catch (error) {
            throw new Error('Error fetching companies: ' + error.message);
        }
    }
    static async createCompany(companyData) {
        try {
            const headers = {
                'Content-Type': 'application/json',
            };
            const response = await AuthLite.authenticatedFetch(API_ENDPOINT, {
                method: 'POST',
                headers: headers,
                body: JSON.stringify(companyData)
            });
            if (!response.ok) throw new Error('Failed to create company');
            return await response.json();
        } catch (error) {
            throw new Error('Error creating company: ' + error.message);
        }
    }

    static async updateCompany(id, companyData) {
        try {
            const headers = {
                'Content-Type': 'application/json',
            };
            const response = await AuthLite.authenticatedFetch(API_ENDPOINT + '/' + id, {
                method: 'PUT',
                headers: headers,
                body: JSON.stringify(companyData)
            });
            if (!response.ok) throw new Error('Failed to update company');
            return await response.json();
        } catch (error) {
            throw new Error('Error updating company: ' + error.message);
        }
    }
}

class CompanyModal {
    constructor() {
        this.modal = document.getElementById('companyModal');
        this.form = document.getElementById('companyForm');
        this.currentId = null;
    }

    show(company = null) {
        this.currentId = company ? company.id : null;
        document.getElementById('modalTitle').textContent = company ? 'Edit Company' : 'Add Company';

        // Reset form
        this.form.reset();

        // If editing, populate form with company data
        if (company) {
            this.populateForm(company);
        }

        this.modal.style.display = 'flex';
    }

    hide() {
        this.modal.style.display = 'none';
        this.currentId = null;
        this.form.reset();
    }

    populateForm(company) {
        document.getElementById('companyName').value = company.name || '';
        document.getElementById('companyDescription').value = company.description || '';
        document.getElementById('companyCountries').value = company.countries || '';
        document.getElementById('companyReady').checked = company.ready || false;
        document.getElementById('companyActive').checked = company.active || false;
        document.getElementById('companyFav').checked = company.favourite || false;

        if (company.links) {
            document.getElementById('website').value = company.links.website || '';
            document.getElementById('linkedin').value = company.links.linkedin || '';
            document.getElementById('facebook').value = company.links.facebook || '';
            document.getElementById('twitter').value = company.links.twitter || '';
            document.getElementById('instagram').value = company.links.instagram || '';
            document.getElementById('careerUrl').value = company.links.careerUrl || '';
            document.getElementById('jobsApi').value = company.links.jobsApi || '';
        }
    }

    getFormData() {
        return {
            name: document.getElementById('companyName').value,
            description: document.getElementById('companyDescription').value,
            countries: document.getElementById('companyCountries').value,
            ready: document.getElementById('companyReady').checked,
            active: document.getElementById('companyActive').checked,
            favourite: document.getElementById('companyFav').checked,
            links: {
                website: document.getElementById('website').value,
                linkedin: document.getElementById('linkedin').value,
                facebook: document.getElementById('facebook').value,
                twitter: document.getElementById('twitter').value,
                instagram: document.getElementById('instagram').value,
                careerUrl: document.getElementById('careerUrl').value,
                jobsApi: document.getElementById('jobsApi').value
            }
        };
    }

    async handleSubmit() {
        try {
            const data = this.getFormData();

            if (this.currentId) {
                await CompanyService.updateCompany(this.currentId, data);
            } else {
                await CompanyService.createCompany(data);
            }

            // Refresh the company list
            await app.init();
            this.hide();
        } catch (error) {
            alert(error.message);
        }
    }
}

class CompanyRenderer {
    static getSocialIcon(platform) {
        const icons = {
            website: '<svg width="24" height="24" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20z"/><path d="M2 12h20"/><path d="M12 2a15.3 15.3 0 0 1 4 10 15.3 15.3 0 0 1-4 10 15.3 15.3 0 0 1-4-10 15.3 15.3 0 0 1 4-10z"/></svg>',
            facebook: '<svg width="24" height="24" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M18 2h-3a5 5 0 0 0-5 5v3H7v4h3v8h4v-8h3l1-4h-4V7a1 1 0 0 1 1-1h3z"/></svg>',
            linkedin: '<svg width="24" height="24" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M16 8a6 6 0 0 1 6 6v7h-4v-7a2 2 0 0 0-2-2 2 2 0 0 0-2 2v7h-4v-7a6 6 0 0 1 6-6z"/><rect width="4" height="12" x="2" y="9"/><circle cx="4" cy="4" r="2"/></svg>',
            twitter: '<svg width="24" height="24" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M23 3a10.9 10.9 0 0 1-3.14 1.53 4.48 4.48 0 0 0-7.86 3v1A10.66 10.66 0 0 1 3 4s-4 9 5 13a11.64 11.64 0 0 1-7 2c9 5 20 0 20-11.5a4.5 4.5 0 0 0-.08-.83A7.72 7.72 0 0 0 23 3z"/></svg>',
            instagram: '<svg width="24" height="24" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><rect width="20" height="20" x="2" y="2" rx="5" ry="5"/><path d="M16 11.37A4 4 0 1 1 12.63 8 4 4 0 0 1 16 11.37z"/><line x1="17.5" x2="17.51" y1="6.5" y2="6.5"/></svg>',
            careerUrl: '<svg width="24" height="24" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><rect width="20" height="14" x="2" y="7" rx="2"/><path d="M16 21V5a2 2 0 0 0-2-2h-4a2 2 0 0 0-2 2v16"/></svg>'
        };
        return icons[platform] || '';
    }

    static createCompanyCard(company) {
        const card = document.createElement('div');
        card.className = 'company-card';

        const statusBadges = [];
        if (company.ready) {
            statusBadges.push('<span class="badge badge-ready">Ready</span>');
        }
        if (company.active) {
            statusBadges.push('<span class="badge badge-active">Active</span>');
        }

        const socialLinks = [];
        if (company.links) {
            Object.entries(company.links).forEach(([platform, url]) => {
                if (url) {
                    socialLinks.push(`
                        <a href="${url}" target="_blank" rel="noopener noreferrer"
                           class="social-link" title="${platform}">
                            ${this.getSocialIcon(platform)}
                        </a>
                    `);
                }
            });
        }

        card.innerHTML = `
            <div class="company-header">
                <h2 class="company-name">${company.name}</h2>
                <div class="status-badges">
                    ${statusBadges.join('')}
                </div>
            </div>
            ${company.description ? `
                <div class="company-description">${company.description}</div>
            ` : ''}
            ${company.countries ? `
                <div class="company-country">
                    <strong>Countries:</strong> ${company.countries}
                </div>
            ` : ''}
            <div class="company-buttons">
                ${company.ready ? `
                    <a href="/ui/jobs?company=${company.id}">View Jobs</a>
                ` : ''}
            </div>
            <div class="social-links">
                    ${socialLinks.join('')}
            </div>
        `;

        return card;
    }
}

class CompanyListApp {
    constructor() {
        this.container = document.getElementById('companies-container');
        this.resultsSummary = document.getElementById('resultsSummary');
        this.nameFilter = document.getElementById('nameFilter');
        this.readyFilter = document.getElementById('readyFilter');
        this.favFilter = document.getElementById('favFilter');
        this.activeFilter = document.getElementById('activeFilter');
        this.editCompany = this.editCompany.bind(this);
        this.companies = [];

        // Bind event listeners
        this.nameFilter.addEventListener('input', () => this.applyFilters());
        this.readyFilter.addEventListener('change', () => this.applyFilters());
        this.favFilter.addEventListener('change', () => this.applyFilters());
        this.activeFilter.addEventListener('change', () => this.applyFilters());

        this.page = 0;
        this.size = 100;
        this.loading = false;
        this.lastPage = false;
    }

    async init() {
        try {
            this.sentinel = document.getElementById("sentinel");
            const observer = new IntersectionObserver(
              (entries) => {
                if (entries[0].isIntersecting) {
                  this.loadCompanies();
                }
              },
              { rootMargin: "200px" }
            );
            observer.observe(this.sentinel);
            this.applyFilters();
        } catch (error) {
            this.renderError(error.message);
        }
    }

    editCompany(company) {
        companyModal.show(company);
    }

    updateResultsSummary(filteredCount, totalCount) {
		this.resultsSummary.innerHTML = `
			<div class="results-count">
				Showing <strong>${filteredCount}</strong> ${filteredCount === 1 ? 'company' : 'companies'}
			</div>
			<div class="total-count">
				Total companies: ${totalCount}
			</div>
		`;
	}

    async applyFilters() {
        this.container.innerHTML = '';
        this.page = 0;
        this.lastPage = false;
        this.companies = [];
        this.loadCompanies();
    }

    async loadCompanies() {
        if (this.loading || this.lastPage) return;
        this.loading = true;
        const nameSearch = this.nameFilter.value.toLowerCase();
        const readyOnly = this.readyFilter.checked;
        const activeOnly = this.activeFilter.checked;
        const favOnly = this.favFilter.checked;
        const url = this.buildCompanyFilterUrl({nameSearch, activeOnly, readyOnly, favOnly});
        var response = await CompanyService.fetchCompanies(url);
        this.companies.push.apply(this.companies, response.content);
        this.updateResultsSummary(this.companies.length, response.totalElements);
        this.renderCompanies(response.content);
        this.page++;
        this.lastPage = response.last;
        this.loading = false;
    }

    buildCompanyFilterUrl({nameSearch, activeOnly, readyOnly, favOnly}) {
        const params = new URLSearchParams();

        if (nameSearch?.trim()) {
          params.set("search", nameSearch.trim());
        }

        if (activeOnly === true) {
          params.set("active", "true");
        }

        if (readyOnly === true) {
          params.set("ready", "true");
        }

        if (favOnly === true) {
          params.set("favourite", "true");
        }

        // always add paging & sorting
        params.set("sort", "createdAt,desc");
        params.set("page", this.page);
        params.set("size", this.size);

        return `?${params.toString()}`;
    }

    renderCompanies(companies) {
        if (companies.length === 0) {
            this.container.innerHTML = `
                <div class="no-results">
                    No companies found matching your criteria
                </div>
            `;
            return;
        }

        companies.forEach(company => {
            const card = CompanyRenderer.createCompanyCard(company);
            card.style.position = 'relative';

            const favButton = document.createElement('button');
            favButton.className = 'favorite-btn';
            favButton.title = 'Favorite'
            if (company.favourite) {
                favButton.classList.toggle('favorited');
            }
            favButton.innerHTML = `
                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" width="24" height="24" fill="currentColor">
                    <path d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z" />
                </svg>
            `;
            favButton.addEventListener('click', (e) => {
                e.stopPropagation();
                this.favoriteCompany(company.id);
            });
            const statusDiv = card.querySelector('.status-badges');
            statusDiv.appendChild(favButton);

            const editButton = document.createElement('button');
            editButton.className = 'edit-button';
            editButton.title = 'Edit Company'
            editButton.innerHTML = `
                <svg width="24" height="24" fill="none" stroke-width="2" stroke="currentColor" viewBox="0 0 24 24">
                    <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"></path>
                    <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"></path>
                </svg>
            `;
            editButton.addEventListener('click', (e) => {
                e.stopPropagation();
                this.editCompany(company);
            });
            const socialDiv = card.querySelector('.social-links');
            socialDiv.appendChild(editButton);

            this.container.appendChild(card);
        });
    }

    renderError(message) {
        this.container.innerHTML = `
            <div class="error-message">
                ${message}
            </div>
        `;
        this.updateResultsSummary(0, 0);
    }

    favoriteCompany(companyId) {
      const url = API_ENDPOINT + "/" + companyId + "/favourite";
      const button = event.target;
      AuthLite.authenticatedFetch(url, {
        method: 'PATCH',
      }).then(response => {
          if (response.ok) {
            button.classList.toggle('favorited');
            console.log(`Company ${companyId} favorited successfully.`);
            // Refresh the company list
            app.init();
          } else {
            console.error(`Failed to favorite company ${companyId}.`);
          }
        })
        .catch(error => {
          console.error('Error:', error);
        });
    }
}
let app;
let companyModal;
// Initialize the app when the DOM is loaded
document.addEventListener('DOMContentLoaded', () => {
    app = new CompanyListApp();
    companyModal = new CompanyModal();
    app.init();
});