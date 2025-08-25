/**
 * Kamvithy Event Platform - Main JavaScript File
 * Common functionality for the application
 */

// Application namespace
const Kamvithy = {
    // Configuration
    config: {
        apiBaseUrl: '/api',
        animationDuration: 300,
        alertTimeout: 5000
    },
    
    // Utility functions
    utils: {
        // Show alert message
        showAlert: function(message, type = 'info') {
            const alertHtml = `
                <div class="alert alert-${type} alert-dismissible fade show" role="alert">
                    <i class="fas ${this.getAlertIcon(type)} me-2"></i>
                    ${message}
                    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                </div>
            `;
            
            // Find or create alert container
            let alertContainer = document.getElementById('alert-container');
            if (!alertContainer) {
                alertContainer = document.createElement('div');
                alertContainer.id = 'alert-container';
                alertContainer.className = 'container mt-3';
                document.body.insertAdjacentElement('afterbegin', alertContainer);
            }
            
            alertContainer.insertAdjacentHTML('beforeend', alertHtml);
            
            // Auto dismiss
            setTimeout(() => {
                const alerts = alertContainer.querySelectorAll('.alert');
                if (alerts.length > 0) {
                    const oldestAlert = alerts[0];
                    oldestAlert.remove();
                }
            }, Kamvithy.config.alertTimeout);
        },
        
        // Get icon for alert type
        getAlertIcon: function(type) {
            const icons = {
                'success': 'fa-check-circle',
                'danger': 'fa-exclamation-triangle',
                'warning': 'fa-exclamation-triangle',
                'info': 'fa-info-circle',
                'primary': 'fa-info-circle'
            };
            return icons[type] || 'fa-info-circle';
        },
        
        // Format date
        formatDate: function(dateString) {
            const date = new Date(dateString);
            return date.toLocaleDateString('en-US', {
                year: 'numeric',
                month: 'long',
                day: 'numeric'
            });
        },
        
        // Format time
        formatTime: function(dateString) {
            const date = new Date(dateString);
            return date.toLocaleTimeString('en-US', {
                hour: '2-digit',
                minute: '2-digit'
            });
        },
        
        // Debounce function
        debounce: function(func, wait) {
            let timeout;
            return function executedFunction(...args) {
                const later = () => {
                    clearTimeout(timeout);
                    func(...args);
                };
                clearTimeout(timeout);
                timeout = setTimeout(later, wait);
            };
        },
        
        // Copy text to clipboard
        copyToClipboard: function(text) {
            if (navigator.clipboard) {
                navigator.clipboard.writeText(text).then(() => {
                    this.showAlert('Copied to clipboard!', 'success');
                }).catch(() => {
                    this.showAlert('Failed to copy to clipboard', 'danger');
                });
            } else {
                // Fallback for older browsers
                const textArea = document.createElement('textarea');
                textArea.value = text;
                document.body.appendChild(textArea);
                textArea.select();
                try {
                    document.execCommand('copy');
                    this.showAlert('Copied to clipboard!', 'success');
                } catch (err) {
                    this.showAlert('Failed to copy to clipboard', 'danger');
                }
                document.body.removeChild(textArea);
            }
        },
        
        // Animate element
        animate: function(element, animationClass) {
            element.classList.add(animationClass);
            setTimeout(() => {
                element.classList.remove(animationClass);
            }, Kamvithy.config.animationDuration);
        }
    },
    
    // API functions
    api: {
        // Make API request
        request: function(url, options = {}) {
            const defaultOptions = {
                headers: {
                    'Content-Type': 'application/json',
                    'X-Requested-With': 'XMLHttpRequest'
                }
            };
            
            const mergedOptions = { ...defaultOptions, ...options };
            if (mergedOptions.headers) {
                mergedOptions.headers = { ...defaultOptions.headers, ...options.headers };
            }
            
            return fetch(Kamvithy.config.apiBaseUrl + url, mergedOptions)
                .then(response => {
                    if (!response.ok) {
                        throw new Error(`HTTP error! status: ${response.status}`);
                    }
                    return response.json();
                });
        },
        
        // Check authentication status
        checkAuth: function() {
            return this.request('/auth/check');
        },
        
        // Register for event
        registerForEvent: function(eventId) {
            return this.request(`/events/${eventId}/register`, {
                method: 'POST'
            });
        },
        
        // Unregister from event
        unregisterFromEvent: function(eventId) {
            return this.request(`/events/${eventId}/unregister`, {
                method: 'DELETE'
            });
        }
    },
    
    // Event management
    events: {
        // Register for event
        register: function(button, eventId) {
            const originalText = button.innerHTML;
            button.disabled = true;
            button.innerHTML = '<i class="fas fa-spinner fa-spin me-1"></i>Registering...';
            
            // Check if user is authenticated
            Kamvithy.api.checkAuth()
                .then(() => {
                    // User is authenticated, proceed with registration
                    return Kamvithy.api.registerForEvent(eventId);
                })
                .then(data => {
                    if (data.success) {
                        button.innerHTML = '<i class="fas fa-check me-1"></i>Registered!';
                        button.classList.remove('btn-primary');
                        button.classList.add('btn-success');
                        
                        Kamvithy.utils.showAlert('Successfully registered for the event!', 'success');
                        
                        // Reload page after delay to update participant count
                        setTimeout(() => {
                            window.location.reload();
                        }, 2000);
                    } else {
                        throw new Error(data.message || 'Registration failed');
                    }
                })
                .catch(error => {
                    button.disabled = false;
                    button.innerHTML = originalText;
                    
                    if (error.message.includes('status: 401') || error.message.includes('authentication')) {
                        // Redirect to login
                        window.location.href = `/login?redirect=${encodeURIComponent(window.location.pathname)}`;
                    } else {
                        Kamvithy.utils.showAlert(error.message || 'Registration failed. Please try again.', 'danger');
                    }
                });
        },
        
        // Share event
        share: function(platform, eventTitle, eventUrl) {
            const url = encodeURIComponent(eventUrl || window.location.href);
            const title = encodeURIComponent(eventTitle || document.title);
            
            let shareUrl;
            switch(platform) {
                case 'facebook':
                    shareUrl = `https://www.facebook.com/sharer/sharer.php?u=${url}`;
                    break;
                case 'twitter':
                    shareUrl = `https://twitter.com/intent/tweet?url=${url}&text=${title}`;
                    break;
                case 'whatsapp':
                    shareUrl = `https://wa.me/?text=${title}%20${url}`;
                    break;
                case 'linkedin':
                    shareUrl = `https://www.linkedin.com/sharing/share-offsite/?url=${url}`;
                    break;
                case 'telegram':
                    shareUrl = `https://t.me/share/url?url=${url}&text=${title}`;
                    break;
                default:
                    Kamvithy.utils.copyToClipboard(decodeURIComponent(url));
                    return;
            }
            
            if (shareUrl) {
                window.open(shareUrl, '_blank', 'width=600,height=400,scrollbars=yes,resizable=yes');
            }
        }
    },
    
    // Search functionality
    search: {
        // Initialize search
        init: function() {
            const searchInput = document.getElementById('search');
            if (searchInput) {
                searchInput.addEventListener('input', 
                    Kamvithy.utils.debounce(this.handleSearch.bind(this), 300)
                );
            }
        },
        
        // Handle search input
        handleSearch: function(event) {
            const query = event.target.value.trim();
            if (query.length >= 3) {
                this.performSearch(query);
            }
        },
        
        // Perform search
        performSearch: function(query) {
            // Implementation would depend on search endpoint
            console.log('Searching for:', query);
        }
    },
    
    // Form handling
    forms: {
        // Initialize form validation
        initValidation: function() {
            const forms = document.querySelectorAll('.needs-validation');
            forms.forEach(form => {
                form.addEventListener('submit', this.handleSubmit.bind(this));
                
                // Add real-time validation
                const inputs = form.querySelectorAll('input, select, textarea');
                inputs.forEach(input => {
                    input.addEventListener('blur', this.validateField.bind(this));
                    input.addEventListener('input', this.clearValidation.bind(this));
                });
            });
        },
        
        // Handle form submission
        handleSubmit: function(event) {
            const form = event.target;
            if (!form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
            }
            form.classList.add('was-validated');
        },
        
        // Validate individual field
        validateField: function(event) {
            const field = event.target;
            if (field.checkValidity()) {
                field.classList.remove('is-invalid');
                field.classList.add('is-valid');
            } else {
                field.classList.remove('is-valid');
                field.classList.add('is-invalid');
            }
        },
        
        // Clear validation state
        clearValidation: function(event) {
            const field = event.target;
            if (field.classList.contains('is-invalid') && field.value.trim() !== '') {
                field.classList.remove('is-invalid');
                if (field.checkValidity()) {
                    field.classList.add('is-valid');
                }
            }
        }
    },
    
    // UI enhancements
    ui: {
        // Initialize tooltips
        initTooltips: function() {
            const tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
            tooltipTriggerList.map(function (tooltipTriggerEl) {
                return new bootstrap.Tooltip(tooltipTriggerEl);
            });
        },
        
        // Initialize popovers
        initPopovers: function() {
            const popoverTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="popover"]'));
            popoverTriggerList.map(function (popoverTriggerEl) {
                return new bootstrap.Popover(popoverTriggerEl);
            });
        },
        
        // Smooth scroll to element
        scrollTo: function(element) {
            if (typeof element === 'string') {
                element = document.querySelector(element);
            }
            if (element) {
                element.scrollIntoView({
                    behavior: 'smooth',
                    block: 'start'
                });
            }
        },
        
        // Toggle view mode (grid/list)
        toggleView: function(viewType) {
            const container = document.getElementById('events-grid');
            if (!container) return;
            
            if (viewType === 'list') {
                container.classList.remove('row');
                container.classList.add('list-view');
                
                const cards = container.querySelectorAll('.col-lg-4, .col-md-6');
                cards.forEach(card => {
                    card.className = 'col-12 mb-3';
                });
            } else {
                container.classList.remove('list-view');
                container.classList.add('row');
                
                const cards = container.querySelectorAll('.col-12');
                cards.forEach(card => {
                    card.className = 'col-lg-4 col-md-6 mb-4';
                });
            }
        }
    },
    
    // Initialize application
    init: function() {
        document.addEventListener('DOMContentLoaded', () => {
            // Initialize components
            this.search.init();
            this.forms.initValidation();
            this.ui.initTooltips();
            this.ui.initPopovers();
            
            // Add loading state on real form submissions (avoids blocking the submit)
            document.addEventListener('submit', (event) => {
                const form = event.target;
                if (!(form instanceof HTMLFormElement)) return;
                // Only apply to normal POST forms
                const method = (form.getAttribute('method') || 'get').toLowerCase();
                if (method !== 'post') return;
                const button = form.querySelector('button[type="submit"]');
                if (!button) return;
                // If form is invalid, browser may cancel submit; skip UI change here
                if (typeof form.checkValidity === 'function' && !form.checkValidity()) return;
                const originalText = button.innerHTML;
                button.dataset.originalText = originalText;
                button.disabled = true;
                button.innerHTML = '<i class="fas fa-spinner fa-spin me-2"></i>Processing...';
                // No re-enable timer here; page will navigate. If server returns same page,
                // the button will render fresh. This prevents race conditions cancelling submit.
            }, true);
            
            // Handle back to top button
            const backToTopButton = document.getElementById('back-to-top');
            if (backToTopButton) {
                window.addEventListener('scroll', () => {
                    if (window.pageYOffset > 300) {
                        backToTopButton.style.display = 'block';
                    } else {
                        backToTopButton.style.display = 'none';
                    }
                });
                
                backToTopButton.addEventListener('click', () => {
                    window.scrollTo({
                        top: 0,
                        behavior: 'smooth'
                    });
                });
            }
            
            // Console welcome message
            console.log('🎉 Welcome to Kamvithy Event Platform!');
            console.log('Made with ❤️ for Cambodia');
        });
    }
};

// Global functions for backward compatibility
function registerForEvent(button) {
    const eventId = button.getAttribute('data-event-id');
    if (eventId) {
        Kamvithy.events.register(button, eventId);
    }
}

function shareEvent(platform, title, url) {
    Kamvithy.events.share(platform, title, url);
}

function copyEventLink() {
    Kamvithy.utils.copyToClipboard(window.location.href);
}

function toggleView(viewType) {
    Kamvithy.ui.toggleView(viewType);
}

// Initialize the application
Kamvithy.init();
