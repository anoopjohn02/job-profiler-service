const BASE_URL = window.location.origin;
const API_ENDPOINT = BASE_URL + "/v1/profile";
let profileModal;
document.addEventListener('DOMContentLoaded', () => {
    profileModal = new ProfileModal();
    init();
});

async function init() {
    const data = await fetchProfile();
    profileModal.populateForm(data);
}

async function fetchProfile() {
    try {
        const response = await AuthLite.authenticatedFetch(API_ENDPOINT);
        if (!response.ok) {
            throw new Error('Failed to fetch profile');
        }
        return await response.json();
    } catch (error) {
        throw new Error('Error fetching profile: ' + error.message);
    }
}

class ProfileModal {
    constructor() {
        this.form = document.getElementById('profileForm');
    }

    populateForm(profile) {
        document.getElementById('resume').value = profile.defaultResume || '';
    }

    getFormData() {
        return {
            defaultResume: document.getElementById('resume').value,
        };
    }

    async handleSubmit() {
        try {
            const data = this.getFormData();
            await saveProfile(data);
        } catch (error) {
            alert(error.message);
        }
    }
}

async function saveProfile(data) {
    try {
        const response = await AuthLite.authenticatedFetch(API_ENDPOINT, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(data)
        });
        if (!response.ok) throw new Error('Failed to save profile');
        return await response.json();
    } catch (error) {
        throw new Error('Error creating job: ' + error.message);
    }
}