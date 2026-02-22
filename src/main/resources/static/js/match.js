const BASE_URL = window.location.origin;
const API_ENDPOINT = BASE_URL + "/v1/jobs";
const AI_ENDPOINT = `${window.__ENV__.API_AI_URL}` + "/v1/jobs";
const PROFILE_API_ENDPOINT = BASE_URL + "/v1/profile";
const BOT_IMG = BASE_URL + "/images/robot.jpg";
const PERSON_IMG = BASE_URL + "/images/man.png";
const BOT_NAME = "BOT";
const PERSON_NAME = "You";
// Get company ID from URL
const urlParams = new URLSearchParams(window.location.search);
const jobId = urlParams.get('job');

async function processStreamingResponse() {
  const output = document.getElementById('output');
  const loadingIndicator = document.getElementById('loading');

  // Clear previous content
  output.textContent = '';

  // Show loading indicator
  loadingIndicator.style.display = 'inline';

  try {
      const response = await AuthLite.authenticatedFetch(AI_ENDPOINT+"/"+jobId+"/match", {
          method: 'GET',
          headers: {
              'Accept': 'text/event-stream'
          }
      });

      const reader = response.body.getReader();
      const decoder = new TextDecoder();

      let buffer = "";
      while (true) {
          const { value, done } = await reader.read();

          if (done) {
              break;
          }

          buffer += decoder.decode(value, { stream: true });

          // Process full SSE events

          const events = buffer.split("\n\n");
          buffer = events.pop(); // keep incomplete part

          for (const event of events) {
              const data = event.replaceAll("data:", "");
              output.innerHTML += formatText(data);
          }

      }
  } catch (error) {
      output.textContent = 'Error: ' + error.message;
  } finally {
      // Hide loading indicator
      loadingIndicator.style.display = 'none';
  }
  var textElement = document.getElementById('output');
  textElement.innerHTML = marked.parse(textElement.innerHTML);
}

async function fetchJob() {
    try {
        const response = await AuthLite.authenticatedFetch(API_ENDPOINT + "/" + jobId);
        if (!response.ok) {
            throw new Error('Failed to fetch job details');
        }
        return await response.json();
    } catch (error) {
        throw new Error('Error fetching job details: ' + error.message);
    }
}

function updateJobDetails(job) {
    const jobHeaderElement = document.querySelector('.job-header');
    jobHeaderElement.innerHTML = `
        <h1 class="job-name-heading">${job.title}</h1>
        <div class="job-company">${job.companyName} ${job.location}</div>
        <!-- <div class="job-match">${job.match}% Match</div> -->
        ${job.relocation ? '<span class="badge badge-relocation">Relocation Available</span>' : ''}
    `;
    const tab2HeaderElement = document.getElementById('tab2-header');
    tab2HeaderElement.innerHTML = `
        <a href=${job.url} class="mt-4 px-6 py-2 bg-blue-500 text-white rounded-md hover:bg-blue-600 transition-colors">
            Apply Now
        </a>
        <button class="btn btn-primary" onclick="processStreamingResponse()">Start Analysis</button>
    `;

    const jdElement = document.getElementById('jd');
    jdElement.innerHTML = `${formatText(job.description)}`;

    const statusDropdown = document.getElementById('status');
    statusDropdown.value = job.status;
}

async function updateStatus() {
    const statusDropdown = document.getElementById('status');
    const statusMessage = document.getElementById('statusMessage');
	const selectedStatus = statusDropdown.value;
	// Show loading message
	statusMessage.className = 'status-message loading';
	statusMessage.textContent = 'Updating status...';
	try {
		// Make API call
		const response = await AuthLite.authenticatedFetch(API_ENDPOINT+"/"+jobId+"/status/"+selectedStatus, {
			method: 'PATCH',
			headers: {
				'Content-Type': 'application/json',
			},
			body: JSON.stringify({
				status: selectedStatus
			})
		});

		if (response.ok) {
			const data = await response.json();
			statusMessage.className = 'status-message success';
			statusMessage.textContent = `Status updated to: ${selectedStatus}`;
			console.log('API Response:', data);
		} else {
			throw new Error('API request failed');
		}
	} catch (error) {
		statusMessage.className = 'status-message error';
		statusMessage.textContent = 'Failed to update status. Please try again.';
		console.error('Error:', error);
	}

	// Hide message after 3 seconds
	setTimeout(() => {
		statusMessage.style.display = 'none';
	}, 3000);
}

async function init() {
    try {
        const tabs = document.querySelectorAll('.tab');
        const contents = document.querySelectorAll('.tab-content');
        tabs.forEach(tab => {
            tab.addEventListener('click', () => {
                // Remove active class from all tabs and contents
                tabs.forEach(t => t.classList.remove('active'));
                contents.forEach(c => c.classList.remove('active'));

                // Add active class to clicked tab
                tab.classList.add('active');

                // Show corresponding content
                const targetId = tab.getAttribute('data-tab');
                document.getElementById(targetId).classList.add('active');
            });
        });
        const job = await fetchJob();
        updateJobDetails(job);
        updateJobResume();
        updateResumeAnalysis();
        updateQAChat();

        msgerForm = document.getElementById("msger-inputarea");
        msgerInput = document.getElementById("msger-input");
        msgerForm.addEventListener("submit", event => {
            event.preventDefault();
            const msgText = msgerInput.value;
            if (!msgText) return;
            appendQAMessage(PERSON_NAME, PERSON_IMG, "right", msgText, formatDate(new Date()));
            msgerInput.value = "";
            processQAStreamingResponse(msgText);
        });
    } catch (error) {
        console.log(error)
    }
}

function appendQAMessage(name, img, side, text, time) {
  //   Simple solution for small apps
  var messageId = crypto.randomUUID();
  const msgHTML = `
    <div class="msg ${side}-msg" style="align-items: flex-start">
      <div class="msg-img" style="background-image: url(${img})"></div>

      <div class="msg-bubble">
        <div class="msg-info">
          <div class="msg-info-name">${name}</div>
          <div class="msg-info-time">${time}</div>
        </div>

        <div class="msg-text" id="${messageId}">${formatText(text)}</div>
      </div>
    </div>
  `;
  const msgerChat = document.getElementById('qa-revisions');
  msgerChat.insertAdjacentHTML("beforeend", msgHTML);
  msgerChat.scrollTop += 500;
  return messageId;
}

async function processQAStreamingResponse(msgText) {
  const loadingIndicator = document.getElementById('qa-loading');
  var messageId = appendQAMessage(BOT_NAME, BOT_IMG, "left", "", formatDate(new Date()));

  // Show loading indicator
  loadingIndicator.style.display = 'inline';

  try {
      var chatMessage = {
        question: msgText
      };
      // Replace with your actual API endpoint
      const response = await AuthLite.authenticatedFetch(AI_ENDPOINT+"/"+jobId+"/questions", {
          method: 'POST',
          headers: {
              'Accept': 'text/event-stream',
              'Content-Type': 'application/json'
          },
          body: JSON.stringify(chatMessage)
      });
      var textElement = document.getElementById(messageId);
      if (!response.ok) {
        var messageText = document.createTextNode('Network response was not ok');
        textElement.appendChild(messageText);
        throw new Error('Network response was not ok');
      }

      const reader = response.body.getReader();
      const decoder = new TextDecoder();

      let buffer = "";
      while (true) {
          const { value, done } = await reader.read();
          if (done) {
              break;
          }
          buffer += decoder.decode(value, { stream: true });
          console.log(buffer);

          const events = buffer.split("\n\n");
          buffer = events.pop(); // keep incomplete part

          for (const event of events) {
              const data = event.replaceAll("data:", "");
              textElement.innerHTML += formatText(data);
          }

      }
  } catch (error) {
      output.textContent = 'Error: ' + error.message;
  } finally {
      // Hide loading indicator
      loadingIndicator.style.display = 'none';
  }
  var textElement = document.getElementById(messageId);
  textElement.innerHTML = marked.parse(textElement.innerHTML);
}

document.addEventListener('DOMContentLoaded', () => {
    init();
    document.getElementById('status').addEventListener('change', async function() {
       updateStatus();
    });
    document.getElementById('importBtn').addEventListener('click', async function() {
        const profile = await fetchProfile();
        document.getElementById('resume').value = profile.defaultResume || '';
    });

});

async function fetchResume() {
    try {
        const response = await AuthLite.authenticatedFetch(API_ENDPOINT+"/"+jobId+"/resume");
        if (!response.ok) {
            throw new Error('Failed to fetch profile');
        }
        return await response.json();
    } catch (error) {
        throw new Error('Error fetching profile: ' + error.message);
    }
}

async function fetchProfile() {
    try {
        const response = await AuthLite.authenticatedFetch(PROFILE_API_ENDPOINT);
        if (!response.ok) {
            throw new Error('Failed to fetch profile');
        }
        return await response.json();
    } catch (error) {
        throw new Error('Error fetching profile: ' + error.message);
    }
}

async function saveResume() {
    const resumeSaveMessage = document.getElementById('resumeSaveMessage');
    try {
        resumeSaveMessage.className = 'status-message loading';
	    resumeSaveMessage.textContent = 'Updating status...';
        const data = this.getResumeFormData();
        const response = await AuthLite.authenticatedFetch(API_ENDPOINT+"/"+jobId+"/resume", {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(data)
        });
        if (response.ok) {
            resumeSaveMessage.className = 'status-message success';
			resumeSaveMessage.textContent = 'Resume saved';
        } else {
            throw new Error('Failed to save profile');
        }
        return await response.json();
    } catch (error) {
        resumeSaveMessage.className = 'status-message error';
		resumeSaveMessage.textContent = 'Failed to update Resume. Please try again.';
    }
    setTimeout(() => {
		resumeSaveMessage.style.display = 'none';
	}, 3000);
}

function getResumeFormData() {
    return {
        resume: document.getElementById('resume').value,
    };
}

function formatDate(date) {
  const h = "0" + date.getHours();
  const m = "0" + date.getMinutes();

  return `${h.slice(-2)}:${m.slice(-2)}`;
}

function formatText(text) {
    return text.replaceAll(/\n/g,"<br>");;
}

async function updateJobResume() {
    const jobProfile = await fetchResume();
    document.getElementById('resume').value = jobProfile.resume || '';
}

async function updateResumeAnalysis() {
    const jobProfileRevisions = await fetchResumeAnalysis();
    const revisions = document.getElementById('revisions');
    for(let i = 0; i < jobProfileRevisions.length; i++) {
        let rev = jobProfileRevisions[i];
        revisions.innerHTML += `<h3>Revision #${i+1}</h3><div class="sync-output">${formatText(rev.report)}</div>`;
    }
}

async function fetchResumeAnalysis() {
    try {
        const response = await AuthLite.authenticatedFetch(API_ENDPOINT+"/"+jobId+"/reports");
        if (!response.ok) {
            throw new Error('Failed to fetch reports');
        }
        return await response.json();
    } catch (error) {
        throw new Error('Error fetching reports: ' + error.message);
    }
}

async function updateQAChat() {
    const chats = await fetchChat();
    const qaRevElement = document.getElementById('qa-revisions');
    for(let i = 0; i < chats.length; i++) {
        let qa = chats[i];
        if(qa.role == 'ai') {
            appendQAMessage(BOT_NAME, BOT_IMG, "left", qa.qa, qa.createdAt);
        } else {
            appendQAMessage(PERSON_NAME, PERSON_IMG, "right", qa.qa, qa.createdAt);
        }
    }
}

async function fetchChat() {
    try {
        const response = await AuthLite.authenticatedFetch(API_ENDPOINT+"/"+jobId+"/qas");
        if (!response.ok) {
            throw new Error('Failed to fetch qas');
        }
        return await response.json();
    } catch (error) {
        throw new Error('Error fetching qas: ' + error.message);
    }
}