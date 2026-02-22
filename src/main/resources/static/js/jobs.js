const BASE_URL = window.location.origin;
const API_ENDPOINT = BASE_URL + "/v1/companies";
const JOB_API_ENDPOINT = BASE_URL + "/v1/jobs";
// Get company ID from URL
const urlParams = new URLSearchParams(window.location.search);
const companyId = urlParams.get('company');

// Function to fetch jobs
async function syncJobs() {
    try {
        if (!companyId) {
            throw new Error('Company ID is required');
        }
        document.getElementById('syncing').style.display = 'inline';
        // Replace this URL with your actual API endpoint
        const response = await AuthLite.authenticatedFetch(API_ENDPOINT + "/" + companyId + "/jobs?sync=True");
        if (!response.ok) {
            throw new Error('Failed to fetch jobs');
        }
        const data = await response.json();
        document.getElementById('syncing').style.display = 'none';
        return data;
    } catch (error) {
        throw error;
    }
}

async function fetchJobs() {
    try {
        const response = await AuthLite.authenticatedFetch(JOB_API_ENDPOINT + "/company/" + companyId);
        if (!response.ok) {
            throw new Error('Failed to fetch jobs');
        }
        return await response.json();
    } catch (error) {
        throw new Error('Error fetching jobs: ' + error.message);
    }
}

// Function to create job card
function createJobCard(job) {
    const status = job.status.toLowerCase()
    return `
        <div class="job-card">
            <h2 class="job-title"><a href="${job.url}">${job.title}</a></h2>
            <span class="status-badge ${status}">${job.status}</span>
            <p class="job-description">${job.location}</p>
            <div class="job-match">${job.match}% Match</div>
            ${job.relocation ? '<span class="badge badge-relocation">Relocation Available</span>' : ''}
            <div class="job-location"><a href="/ui/match?job=${job.id}">Analyse with resume</a></div>
            <div class="job-actions">
                <button class="delete-btn" data-id="${job.id}">Delete</button>
            </div>
        </div>
    `;
}

// Function to render jobs
function renderJobs(jobs) {
    const jobsContainer = document.getElementById('jobs-container');
    if (jobs.length > 0) {
        disableSyncing();
        jobsContainer.innerHTML = jobs.map(job => createJobCard(job)).join('');
        document.querySelectorAll('.delete-btn').forEach(button => {
            button.addEventListener('click', function() {
                const jobId = this.dataset.id;
                deleteJob(jobId);
            });
        });
    } else {
        jobsContainer.innerHTML = `
            <div class="loading" >
            <p>No Jobs available. Start sync </p>
            </div>
        `;
    }
}

// Function to update company name
function updateCompanyName(name) {
    const companyNameElement = document.querySelector('.company-name-heading');
    companyNameElement.textContent = name;
}

// Function to show error
function showError(message) {
    const jobsContainer = document.getElementById('jobs-container');
    jobsContainer.innerHTML = `
        <div class="error">
            <h2>Error</h2>
            <p>${message}</p>
        </div>
    `;
}

async function fetchCompany() {
    try {
        const response = await AuthLite.authenticatedFetch(API_ENDPOINT + "/" + companyId);
        if (!response.ok) {
            throw new Error('Failed to fetch companies');
        }
        return await response.json();
    } catch (error) {
        throw new Error('Error fetching companies: ' + error.message);
    }
}

// Initialize page
async function init() {
    try {
        const company = await fetchCompany();
        updateCompanyName(company.name);
        const data = await fetchJobs()
        renderJobs(data);
    } catch (error) {
        console.log(error)
        showError(error.message);
    }
}

// Delete a job
async function deleteJob(jobId) {
    if (confirm('Are you sure you want to delete this job?')) {
        // Call the backend API to delete the job
        const response = await AuthLite.authenticatedFetch(JOB_API_ENDPOINT + "/" + jobId, {
            method: 'DELETE',
            headers: {
                'Content-Type': 'application/json',
            }
        });
        if (!response.ok) {
            throw new Error(`Failed to delete job: ${response.status} ${response.statusText}`);
        }
        if (response.status !== 204) {
            const data = await response.json();
            console.log('Deletion response:', data);
        } else {
            const data = await fetchJobs()
            renderJobs(data);
        }
    }
}

// Start the application
async function startSyncing() {
    const data = await syncJobs();
    renderJobs(data);
    disableSyncing();
}

function disableSyncing() {
    //document.getElementById('sync-container').style.display = 'none';
}

let jobModal;
document.addEventListener('DOMContentLoaded', () => {
    document.getElementById('startSync').addEventListener('click', startSyncing);
    jobModal = new JobModal();
    init();
});

class JobModal {
    constructor() {
        this.modal = document.getElementById('jobModal');
        this.form = document.getElementById('jobForm');
        this.currentId = null;
    }

    show(job = null) {
        this.currentId = job ? job.id : null;
        document.getElementById('modalTitle').textContent = job ? 'Edit Job' : 'Add Job';

        // Reset form
        this.form.reset();

        // If editing, populate form with company data
        if (job) {
            this.populateForm(job);
        }

        this.modal.style.display = 'flex';
    }

    hide() {
        this.modal.style.display = 'none';
        this.currentId = null;
        this.form.reset();
    }

    populateForm(job) {
        document.getElementById('title').value = job.title || '';
        document.getElementById('url').value = job.url || '';
        document.getElementById('jobDescription').value = job.details || '';
    }

    getFormData() {
        return {
            title: document.getElementById('title').value,
            url: document.getElementById('url').value,
            details: document.getElementById('jobDescription').value,
        };
    }

    async handleSubmit() {
        try {
            const data = this.getFormData();

            if (this.currentId) {
                await updateJob(this.currentId, data);
            } else {
                await addJob(data);
            }
            // Refresh the job list
            await init();
            this.hide();
        } catch (error) {
            alert(error.message);
        }
    }
}

async function addJob(jobData) {
    try {
        const response = await AuthLite.authenticatedFetch(JOB_API_ENDPOINT + "/company/" + companyId, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(jobData)
        });
        if (!response.ok) throw new Error('Failed to create job');
        return await response.json();
    } catch (error) {
        throw new Error('Error creating job: ' + error.message);
    }
}

async function updateJob(id, jobData) {
    try {
        const response = await AuthLite.authenticatedFetch(JOB_API_ENDPOINT + '/' + id, {
            method: 'PATCH',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(jobData)
        });
        if (!response.ok) throw new Error('Failed to update job');
        return await response.json();
    } catch (error) {
        throw new Error('Error updating job: ' + error.message);
    }
}