const BASE_URL = window.location.origin;
const API_ENDPOINT = BASE_URL + "/v1/revisions/sync";

async function startSyncing() {
    const output = document.getElementById('output');
    const loadingIndicator = document.getElementById('loading');
    const button = document.getElementById('startSync');

    // Clear previous content
    output.textContent = '';

    // Show loading indicator
    loadingIndicator.style.display = 'inline';
    button.disabled = true;

    try {
        // Replace with your actual API endpoint
        const response = await AuthLite.authenticatedFetch(API_ENDPOINT, {
            method: 'GET',
            headers: {
                'Accept': 'text/event-stream'
            }
        });

        const reader = response.body.getReader();
        const decoder = new TextDecoder();

        while (true) {
            const { value, done } = await reader.read();

            if (done) {
                break;
            }

            // Decode and display the incoming chunk
            const chunk = decoder.decode(value, { stream: true });
            output.innerHTML += chunk;
        }
    } catch (error) {
        output.textContent = 'Error: ' + error.message;
    } finally {
        // Hide loading indicator and re-enable button
        loadingIndicator.style.display = 'none';
        button.disabled = false;
    }
}

document.addEventListener('DOMContentLoaded', () => {
    document.getElementById('startSync').addEventListener('click', startSyncing);
});