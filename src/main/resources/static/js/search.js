const BASE_URL = window.location.origin;
const API_ENDPOINT = BASE_URL + "/v1/jobs";
// Job DTO structure
class JobDTO {
    constructor(title, company, match, location, relocation, url, id, status) {
        this.title = title;
        this.company = company;
        this.match = match;
        this.location = location;
        this.relocation = relocation;
        this.url = url;
        this.id = id;
        this.status = status.toLowerCase()
    }
}

// State management
let jobs = [];
let filters = {
    relocation: false,
    minMatch: 0,
    status: "all"
};

// Fetch jobs from server
async function fetchJobs() {
    try {
        // Replace with your actual API endpoint
        const response = await AuthLite.authenticatedFetch(API_ENDPOINT);
        const data = await response.json();
        jobs = data.map(job => new JobDTO(
            job.title,
            job.companyName,
            job.match,
            job.location,
            job.relocation,
            job.url,
            job.id,
            job.status
        ));
        renderJobs();
    } catch (error) {
        console.error('Error fetching jobs:', error);
        document.getElementById('jobList').innerHTML = `
            <div class="no-results">
                Failed to load jobs. Please try again later.
            </div>
        `;
    }
}

// Apply filters and render jobs
function renderJobs() {
    const filteredJobs = jobs.filter(job => {
        if (filters.relocation && !job.relocation) return false;
        if (filters.status !='all' && job.status != filters.status) return false;
        if (job.match < filters.minMatch) return false;
        return true;
    });
    updateResultsSummary(filteredJobs.length, jobs.length);
    const jobList = document.getElementById('jobList');

    if (filteredJobs.length === 0) {
        jobList.innerHTML = `
            <div class="no-results">
                No jobs match your filters.
            </div>
        `;
        return;
    }

    jobList.innerHTML = filteredJobs.map(job => `
        <div class="job-card">
            <div class="job-title">
                <a href="${job.url}">${job.title}</a>
                <span class="status-badge ${job.status}">${job.status}</span>
            </div>
            <div class="job-company">${job.company}</div>
            <!-- <div class="job-match">${job.match}% Match</div> -->
            <div class="job-location">${job.location}</div>
            ${job.relocation ? '<span class="badge badge-relocation">Relocation Available</span>' : ''}
            <div class="job-location"><a href="/ui/match?job=${job.id}">Analyse with resume</a></div>
        </div>
    `).join('');
}

function init() {
    // Event listeners for filters
    document.getElementById('relocation').addEventListener('change', (e) => {
        filters.relocation = e.target.checked;
        renderJobs();
    });

    document.getElementById('minMatch').addEventListener('input', (e) => {
        filters.minMatch = parseInt(e.target.value) || 0;
        renderJobs();
    });

    document.getElementById('status').addEventListener('change', (e) => {
        filters.status = e.target.value;
        renderJobs();
    });
}

function updateResultsSummary(filteredCount, totalCount) {
    resultsSummary = document.getElementById('resultsSummary');
	resultsSummary.innerHTML = `
		<div class="results-count">
			Showing <strong>${filteredCount}</strong> ${filteredCount === 1 ? 'job' : 'jobs'}
		</div>
		<div class="total-count">
			Total jobs: ${totalCount}
		</div>
	`;
}
// Initial load
document.addEventListener('DOMContentLoaded', () => {
    init();
    fetchJobs();
});
