const FEEL_LEVEL_EMOJIS = {
    1: '😡',
    2: '😠',
    3: '😐',
    4: '😊',
    5: '😍'
};

document.addEventListener('DOMContentLoaded', function() {
    initFeedbackForm();
    updateAllTimestamps();
});

/**
 * Update all feedback timestamps
 */
function updateAllTimestamps() {
    const timestamps = document.querySelectorAll('.feedback-timestamp');
    timestamps.forEach(ts => {
        const date = ts.getAttribute('data-timestamp');
        if (date) {
            ts.textContent = ' · ' + formatRelativeTime(date);
        }
    });
}

function initFeedbackForm() {
    const form = document.getElementById('feedbackForm');
    if (!form) return;

    const slider = document.getElementById('feelLevel');
    const emojiSpan = document.getElementById('feelLevelEmoji');
    const contentArea = document.getElementById('content');
    const charCounter = document.getElementById('charCounter');
    const submitBtn = document.getElementById('submitFeedbackBtn');

    const creationId = form.dataset.creationId;

    const typeError = document.getElementById('type-error');
    const contentError = document.getElementById('content-error');
    const authorError = document.getElementById('author-error');

    if (slider && emojiSpan) {
        emojiSpan.textContent = FEEL_LEVEL_EMOJIS[slider.value];

        slider.addEventListener('input', function() {
            emojiSpan.textContent = FEEL_LEVEL_EMOJIS[this.value];
        });
    }

    if (contentArea && charCounter) {
        contentArea.addEventListener('keyup', function() {
            charCounter.textContent = this.value.length + '/' + this.maxLength;
        });
    }

    form.addEventListener('submit', function(event) {
        event.preventDefault();
        event.stopPropagation();

        if (!validateForm(form)) {
            return;
        }

        setSubmitButtonState(submitBtn, true);

        const formData = {
            type: form.querySelector('input[name="type"]:checked').value,
            feelLevel: parseInt(slider.value, 10),
            content: contentArea.value,
            authorName: document.getElementById('authorName').value
        };

        fetch(`/creations/${creationId}/feedback`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(formData),
        })
            .then(response => {
                if (!response.ok) {
                    return response.json().then(err => {
                        throw new Error(err.message || 'Submission failed. Please try again.');
                    });
                }
                return response.json();
            })
            .then(newFeedback => {
                showToast('Feedback submitted successfully!', 'success');
                resetForm(form, emojiSpan, charCounter);

                prependNewFeedback(newFeedback);

                const emptyState = document.getElementById('feedbackEmptyState');
                if (emptyState) {
                    emptyState.remove();
                }
            })
            .catch(error => {
                console.error('Feedback submission error:', error);
                showToast(error.message || 'Failed to submit feedback.', 'danger');
            })
            .finally(() => {
                setSubmitButtonState(submitBtn, false);
            });
    });

    /**
     * Validation form
     */
    function validateForm(form) {
        let isValid = true;

        typeError.style.display = 'none';
        contentError.textContent = '';
        authorError.textContent = '';
        form.classList.remove('was-validated');

        const selectedType = form.querySelector('input[name="type"]:checked');
        if (!selectedType) {
            typeError.textContent = 'Please select a feedback type (Roasting or Toasting).';
            typeError.style.display = 'block';
            isValid = false;
        }

        if (!contentArea.checkValidity()) {
            contentError.textContent = contentArea.validationMessage;
            isValid = false;
        }

        const authorInput = document.getElementById('authorName');
        if (!authorInput.checkValidity()) {
            authorError.textContent = authorInput.validationMessage;
            isValid = false;
        }

        if (!isValid) {
            form.classList.add('was-validated');
        }

        return isValid;
    }
}

/**
 * Change submit button state
 */
function setSubmitButtonState(button, isLoading) {
    if (isLoading) {
        button.disabled = true;
        button.innerHTML = '<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> Submitting...';
    } else {
        button.disabled = false;
        button.innerHTML = 'Submit Feedback';
    }
}

/**
 * Reset form
 */
function resetForm(form, emojiSpan, charCounter) {
    form.reset();
    form.classList.remove('was-validated');
    if (emojiSpan) emojiSpan.textContent = FEEL_LEVEL_EMOJIS[3];
    if (charCounter) charCounter.textContent = '0/10000';

    document.getElementById('type-error').style.display = 'none';
    document.getElementById('content-error').textContent = '';
    document.getElementById('author-error').textContent = '';
}

/**
 * Add new feedback
 */
function prependNewFeedback(fb) {
    const listContainer = document.getElementById('feedbackListContainer');
    if (!listContainer) return;

    const card = document.createElement('div');
    card.className = `card feedback-card mb-3 shadow-sm ${fb.type === 'ROASTING' ? 'roasting-border' : 'tosting-border'}`;
    card.setAttribute('data-feedback-id', fb.id);

    let starsHtml = '';
    for (let i = 1; i <= 5; i++) {
        starsHtml += `<i class="bi ${i <= fb.feelLevel ? 'bi-star-fill' : 'bi-star'}"></i> `;
    }

    card.innerHTML = `
        <div class="card-body">
            <div class="d-flex justify-content-between align-items-center mb-2">
                <div>
                    <span class="badge ${fb.type === 'ROASTING' ? 'bg-danger-soft' : 'bg-success-soft'} fw-bold">
                        <i class="bi ${fb.type === 'ROASTING' ? 'bi-fire' : 'bi-emoji-smile'} me-1"></i> ${fb.type}
                    </span>
                </div>
                <div class="stars text-warning" title="Level: ${fb.feelLevel}/5">
                    ${starsHtml}
                </div>
            </div>
            <p class="card-text">${escapeHTML(fb.content)}</p>
            <small class="text-muted d-block text-end">
                &mdash; <strong>${escapeHTML(fb.authorName)}</strong>
                <span class="feedback-timestamp" data-timestamp="${fb.createdAt}" title="${fb.createdAt}">
                    · ${formatRelativeTime(fb.createdAt)}
                </span>
            </small>
        </div>
    `;

    listContainer.prepend(card);
}

function escapeHTML(str) {
    return str.replace(/[&<>"']/g, function(m) {
        return {
            '&': '&amp;',
            '<': '&lt;',
            '>': '&gt;',
            '"': '&quot;',
            "'": '&#39;'
        }[m];
    });
}