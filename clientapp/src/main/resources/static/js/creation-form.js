document.addEventListener('DOMContentLoaded', function() {
    initCreationForm();
});

/**
 * Initialize creation form
 */
function initCreationForm() {
    const form = document.getElementById('creationForm');
    if (!form) return;

    const ownerNameInput = document.getElementById('ownerName');
    const titleInput = document.getElementById('title');
    const descriptionInput = document.getElementById('description');
    const coverInput = document.getElementById('cover');
    const linkInput = document.getElementById('link');
    const submitBtn = document.getElementById('submitCreationBtn');

    const coverPreview = document.getElementById('coverPreview');
    const titleCounter = document.getElementById('title-counter');
    const descriptionCounter = document.getElementById('description-counter');
    const formErrorAlert = document.getElementById('form-error-alert');

    const urlPattern = /^(https?:\/\/)?([\da-z\.-]+)\.([a-z\.]{2,6})([\/\w \.-]*)*\/?$/;

    coverInput.addEventListener('input', function() {
        const url = this.value;
        if (url && urlPattern.test(url)) {
            coverPreview.src = url;
        } else if (!url) {
            coverPreview.src = 'https://husadakaryajaya.ac.id/wp-content/uploads/2024/03/placeholder-46.png';
        }
    });
    coverPreview.onerror = function() {
        coverPreview.src = 'https://husadakaryajaya.ac.id/wp-content/uploads/2024/03/placeholder-46.png';
    };

    initCounter(titleInput, titleCounter);
    initCounter(descriptionInput, descriptionCounter);

    form.addEventListener('submit', function(event) {
        event.preventDefault();

        formErrorAlert.classList.add('d-none');
        formErrorAlert.textContent = '';

        if (!validateForm()) {
            showToast('Please fix the errors in the form.', 'danger');
            return;
        }

        setSubmitButtonState(submitBtn, true);

        const formData = {
            ownerName: ownerNameInput.value,
            title: titleInput.value,
            description: descriptionInput.value,
            cover: coverInput.value,
            link: linkInput.value
        };

        fetch('/creations', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(formData)
        })
            .then(response => {
                if (!response.ok) {
                    return response.json().then(err => {
                        throw new Error(err.message || `Server error: ${response.status}`);
                    });
                }
                return response.json();
            })
            .then(newCreation => {
                showToast('Creation submitted successfully!', 'success');
                window.location.href = `/creations/${newCreation.id}`;
            })
            .catch(error => {
                console.error('Submission failed:', error);
                formErrorAlert.textContent = `Submission Failed: ${error.message}`;
                formErrorAlert.classList.remove('d-none');
                setSubmitButtonState(submitBtn, false);
            });
    });


    /**
     * Validate form
     * @returns {boolean}
     */
    function validateForm() {
        let isValid = true;

        isValid &= validateField(ownerNameInput,
            ownerNameInput.value.length > 0,
            'Owner name is required.');
        isValid &= validateField(ownerNameInput,
            ownerNameInput.value.length <= 50,
            'Owner name must be 50 characters or less.');

        isValid &= validateField(titleInput,
            titleInput.value.length > 0,
            'Title is required.');
        isValid &= validateField(titleInput,
            titleInput.value.length <= 255,
            'Title must be 255 characters or less.');

        isValid &= validateField(descriptionInput,
            descriptionInput.value.length > 0,
            'Description is required.');

        if (coverInput.value.length > 0) {
            isValid &= validateField(coverInput,
                urlPattern.test(coverInput.value),
                'Must be a valid URL.');
        } else {
            validateField(coverInput, true);
        }

        if (linkInput.value.length > 0) {
            isValid &= validateField(linkInput,
                urlPattern.test(linkInput.value),
                'Must be a valid URL.');
        } else {
            validateField(linkInput, true);
        }

        return isValid;
    }

    /**
     * Validation form field
     * @param {HTMLElement} inputEl - Input element
     * @param {boolean} condition - condition
     * @param {string} [errorMessage] - error message
     * @returns {boolean} - Validation result
     */
    function validateField(inputEl, condition, errorMessage) {
        const errorEl = document.getElementById(`${inputEl.id}-error`);

        if (condition) {
            inputEl.classList.remove('is-invalid');
            if (errorEl) errorEl.textContent = '';
            return true;
        } else {
            inputEl.classList.add('is-invalid');
            if (errorEl) errorEl.textContent = errorMessage;
            return false;
        }
    }

    /**
     * Helper for input counter
     */
    function initCounter(inputEl, counterEl) {
        if (!inputEl || !counterEl) return;
        const maxLength = inputEl.maxLength;
        counterEl.textContent = `${inputEl.value.length}/${maxLength}`;
        inputEl.addEventListener('keyup', () => {
            counterEl.textContent = `${inputEl.value.length}/${maxLength}`;
        });
    }

    /**
     * Helper for setting submit button state
     */
    function setSubmitButtonState(button, isLoading) {
        if (isLoading) {
            button.disabled = true;
            button.innerHTML = '<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> Submitting...';
        } else {
            button.disabled = false;
            button.innerHTML = '<i class="bi bi-check-lg me-2"></i> Submit Creation';
        }
    }
}