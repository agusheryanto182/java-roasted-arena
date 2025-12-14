# Roasted Arena - Frontend Development Issues

## Overview

Dokumen ini berisi daftar issue/task untuk frontend development aplikasi Roasted Arena. Frontend akan mengkonsumsi API yang sudah didefinisikan dalam `API_DOCUMENTATION.md`.

**Tech Stack:**

- Spring Boot (untuk serving static files/Thymeleaf)
- Thymeleaf (template engine)
- HTML5, CSS3, JavaScript
- Bootstrap 5 (optional, untuk responsive UI)
- Fetch API atau Axios (untuk API calls)

---

## Setup & Infrastructure Issues

### Issue #F1: Frontend Project Setup & Configuration

**Label:** `setup`, `frontend`, `high-priority`  
**Assignee:** Frontend Lead

**Deskripsi:**
Setup dan konfigurasi project structure untuk frontend application.

**Tasks:**

- [ ] Review folder structure di `clientapp/`:
  ```
  clientapp/
  ├── src/main/
  │   ├── java/client/roasted_arena/
  │   │   ├── RoastedArenaClientApplication.java
  │   │   ├── controllers/ (Thymeleaf controllers)
  │   │   ├── configs/ (WebMVC config, API client config)
  │   │   └── services/ (API client services)
  │   └── resources/
  │       ├── static/
  │       │   ├── css/ (stylesheets)
  │       │   ├── js/ (JavaScript files)
  │       │   └── images/ (assets)
  │       └── templates/ (Thymeleaf templates)
  ```
- [ ] Configure `application.yaml`:
  - Server port: 8081 (berbeda dari backend)
  - API base URL: `http://localhost:8080/api`
  - Static resources location
- [ ] Add dependencies ke `pom.xml`:
  - Spring Boot Web
  - Thymeleaf
  - WebClient atau RestTemplate untuk API calls
  - Lombok (if needed)
- [ ] Create `ApiConfig` class untuk configure API base URL
- [ ] Test application starts tanpa error

**Acceptance Criteria:**

- Frontend application runs pada port 8081
- Dapat access static resources
- API configuration ready
- Project structure organized

**Dependencies:** None

**Estimated Time:** 2-3 hours

---

### Issue #F2: API Client Service Layer

**Label:** `setup`, `api-client`, `high-priority`  
**Assignee:** Frontend Developer

**Deskripsi:**
Create service layer untuk communicate dengan backend API.

**Tasks:**

- [ ] Create `ApiClientService` base class:
  - Initialize WebClient atau RestTemplate
  - Set base URL dari configuration
  - Add common headers (Content-Type, Accept)
  - Add error handling methods
- [ ] Create `CreationApiService`:
  - Method `getAllCreations(page, size, sort, direction)` → returns List<CreationResponse>
  - Method `getCreationById(id)` → returns CreationDetailResponse
  - Method `createCreation(request)` → returns CreationResponse
  - Method `updateCreation(id, request)` → returns CreationResponse
  - Method `deleteCreation(id)` → returns void
- [ ] Create `FeedbackApiService`:
  - Method `getFeedbacksByCreation(creationId, type, sort)` → returns List<FeedbackResponse>
  - Method `createFeedback(creationId, request)` → returns FeedbackResponse
  - Method `deleteFeedback(id)` → returns void
- [ ] Add logging untuk API calls
- [ ] Handle API errors gracefully (show user-friendly messages)
- [ ] Add timeout configuration (5-10 seconds)

**Acceptance Criteria:**

- API service methods functional
- Error handling implemented
- Responses mapped ke POJOs
- Logging untuk debugging

**Dependencies:** Issue #F1

**Estimated Time:** 4-5 hours

---

### Issue #F3: Base Layout & Navigation

**Label:** `ui`, `layout`, `high-priority`  
**Assignee:** Frontend Developer

**Deskripsi:**
Create base layout template dengan navigation yang akan digunakan semua pages.

**Tasks:**

- [ ] Create `layout.html` di `templates/`:
  - Header dengan logo dan navigation
  - Main content area (thymeleaf fragment)
  - Footer
  - Include CSS dan JS references
- [ ] Create navigation menu:
  - Home / Browse Creations
  - Submit Your Creation
  - About
- [ ] Create `style.css` di `static/css/`:
  - Reset CSS / Normalize
  - Color scheme (define primary, secondary colors)
  - Typography (fonts, sizes)
  - Layout utilities
  - Responsive breakpoints
- [ ] Add responsive navigation (hamburger menu untuk mobile)
- [ ] Add favicon dan meta tags (SEO, responsive viewport)
- [ ] Ensure cross-browser compatibility

**Acceptance Criteria:**

- Base layout clean dan professional
- Navigation functional pada all screen sizes
- Responsive design (mobile, tablet, desktop)
- Consistent styling across pages

**Dependencies:** Issue #F1

**Estimated Time:** 4-5 hours

---

## Creations Features Issues

### Issue #F4: Homepage - Browse Creations

**Label:** `feature`, `creations`, `high-priority`  
**Assignee:** Frontend Developer

**Deskripsi:**
Implement homepage untuk browse dan search creations dengan pagination.

**Tasks:**

- [ ] Create `HomeController`:
  - `GET /` → render homepage dengan list creations
  - Fetch data dari CreationApiService
  - Handle pagination parameters
- [ ] Create `index.html` template:
  - Hero section dengan tagline dan CTA
  - Grid/List view untuk creations:
    - Show: cover image, title, owner name, created date
    - Show feedback counts (roasting vs tosting)
    - Show statistics (average levels dengan visual indicator)
  - Pagination controls (Previous, 1, 2, 3, Next)
  - Sorting options (Latest, Most Roasted, Most Tosted)
- [ ] Create `creation-card.css`:
  - Attractive card design
  - Hover effects
  - Responsive grid (1 col mobile, 2 col tablet, 3-4 col desktop)
- [ ] Add loading state (skeleton loaders atau spinner)
- [ ] Add empty state (ketika no creations)
- [ ] Implement client-side filtering (optional)

**Acceptance Criteria:**

- Homepage displays creations dalam grid/list
- Pagination works correctly
- Sorting functional
- Responsive design
- Loading states implemented

**Dependencies:** Issue #F2, Issue #F3

**Estimated Time:** 6-7 hours

---

### Issue #F5: Creation Detail Page

**Label:** `feature`, `creations`, `high-priority`  
**Assignee:** Frontend Developer

**Deskripsi:**
Create page untuk view creation details beserta semua feedbacks.

**Tasks:**

- [ ] Create `CreationController`:
  - `GET /creations/{id}` → render creation detail page
  - Fetch creation dengan feedbacks dari API
  - Handle not found error → redirect ke 404 page
- [ ] Create `creation-detail.html`:
  - Creation information section:
    - Large cover image (with lightbox/modal on click)
    - Title (large, prominent)
    - Description (formatted text)
    - Owner name dan created date
    - External link button (if available)
  - Statistics dashboard:
    - Total feedbacks count
    - Roasting count dengan average level (visual bar/stars)
    - Tosting count dengan average level (visual bar/stars)
    - Visual comparison (chart atau bars)
  - Feedbacks section:
    - Tabs untuk filter (All, Roasting, Tosting)
    - List feedbacks dengan:
      - Type badge (ROASTING in red, TOSTING in green)
      - Feel level indicator (1-5 stars atau emoji)
      - Content text
      - Author name dan timestamp
    - Sort options (Latest, Highest Level, Lowest Level)
  - Add Feedback form (accordion atau modal):
    - Type selector (Roasting / Tosting dengan visual icons)
    - Feel level slider (1-5 dengan emoji feedback)
    - Content textarea (with character counter)
    - Author name input
    - Submit button
- [ ] Create `creation-detail.css` dengan attractive styling
- [ ] Implement feedback submission:
  - Validate form input
  - Call FeedbackApiService.createFeedback()
  - Show success message
  - Refresh feedbacks list
  - Clear form
- [ ] Add social share buttons (optional)

**Acceptance Criteria:**

- Creation details displayed beautifully
- Statistics visual dan easy to understand
- Feedbacks filterable dan sortable
- Feedback form validation works
- Feedback submission successful
- Page responsive

**Dependencies:** Issue #F2, Issue #F3

**Estimated Time:** 8-10 hours

---

### Issue #F6: Create Creation Form Page

**Label:** `feature`, `creations`, `high-priority`  
**Assignee:** Frontend Developer

**Deskripsi:**
Create page dengan form untuk submit new creation.

**Tasks:**

- [ ] Create `CreationController` method:
  - `GET /creations/new` → render form page
  - `POST /creations` → handle form submission
- [ ] Create `creation-form.html`:
  - Form fields:
    - Owner name input (required, max 50 chars)
    - Title input (required, max 255 chars)
    - Description textarea (required, rich text optional)
    - Cover image URL input (optional, with image preview)
    - External link input (optional, URL validation)
  - Character counters untuk text fields
  - Preview button (show how creation will look)
  - Submit button
  - Cancel button (back to home)
- [ ] Add client-side validation:
  - Required fields check
  - Max length validation
  - URL format validation
  - Show error messages clearly
- [ ] Implement form submission:
  - Gather form data
  - Call CreationApiService.createCreation()
  - Show loading state during submission
  - On success: redirect ke creation detail page
  - On error: show error message, keep form data
- [ ] Add image URL validator dengan preview functionality
- [ ] Make form accessible (ARIA labels, keyboard navigation)

**Acceptance Criteria:**

- Form clean dan user-friendly
- Client-side validation works
- Submission successful dengan proper error handling
- Redirects correctly after creation
- Form accessible
- Responsive design

**Dependencies:** Issue #F2, Issue #F3

**Estimated Time:** 5-6 hours

---

### Issue #F7: Edit/Update Creation Page

**Label:** `feature`, `creations`, `medium-priority`  
**Assignee:** Frontend Developer

**Deskripsi:**
Create page untuk edit existing creation (similar ke create form).

**Tasks:**

- [ ] Add to `CreationController`:
  - `GET /creations/{id}/edit` → render edit form
  - Fetch existing creation data
  - Pre-populate form fields
  - `PUT /creations/{id}` → handle update submission
- [ ] Create `creation-edit.html` (atau reuse creation-form.html):
  - Same fields sebagai create form
  - Pre-filled dengan existing data
  - Update button instead of Create
  - Delete button (with confirmation modal)
- [ ] Implement update functionality:
  - Validate updated data
  - Call CreationApiService.updateCreation()
  - Show success message
  - Redirect ke detail page
- [ ] Implement delete functionality:
  - Show confirmation modal: "Are you sure? All feedbacks will be deleted."
  - On confirm: call CreationApiService.deleteCreation()
  - Redirect to homepage
- [ ] Add "discard changes" confirmation jika ada unsaved changes

**Acceptance Criteria:**

- Edit form pre-filled correctly
- Update works dengan validation
- Delete works dengan confirmation
- Proper error handling
- Responsive design

**Dependencies:** Issue #F2, Issue #F3, Issue #F5

**Estimated Time:** 4-5 hours

---

## Feedback Features Issues

### Issue #F8: Feedback Submission Modal/Form Component

**Label:** `feature`, `feedback`, `high-priority`  
**Assignee:** Frontend Developer

**Deskripsi:**
Create reusable feedback submission component dengan UX yang menarik.

**Tasks:**

- [ ] Create `feedback-form.js`:
  - Reusable feedback form component
  - Can be modal atau inline form
  - Handle form state
- [ ] Design feedback type selector:
  - Two large buttons: ROAST IT 🔥 vs TOAST IT 🎉
  - Visual feedback on selection
  - Different color schemes (red untuk roast, green untuk toast)
- [ ] Create feel level selector:
  - Interactive slider atau star rating (1-5)
  - Show emoji yang berubah based on level:
    - Level 1: 😐
    - Level 2: 😕
    - Level 3: 😟 (roast) / 😊 (toast)
    - Level 4: 😠 (roast) / 😄 (toast)
    - Level 5: 🤬 (roast) / 🥰 (toast)
  - Label dinamis: "How harsh?" (roast) vs "How awesome?" (toast)
- [ ] Content textarea:
  - Placeholder berubah based on type
  - Character counter (min 10, max 500 chars)
  - Real-time validation
- [ ] Author name input:
  - Optional: Remember name dalam localStorage
  - Auto-fill jika sudah ada
- [ ] Create `feedback-form.css` dengan attractive animations
- [ ] Add form validation dengan clear error messages
- [ ] Implement submission dengan loading state

**Acceptance Criteria:**

- Form interactive dan engaging
- Type dan level selector visual appealing
- Validation comprehensive
- Smooth animations
- Works dalam modal atau inline
- Mobile-friendly

**Dependencies:** Issue #F2

**Estimated Time:** 6-7 hours

---

### Issue #F9: Feedback List Component dengan Filtering

**Label:** `feature`, `feedback`, `medium-priority`  
**Assignee:** Frontend Developer

**Deskripsi:**
Create component untuk display dan filter feedbacks dengan pagination.

**Tasks:**

- [ ] Create `feedback-list.js`:
  - Fetch feedbacks dari API
  - Handle filtering by type
  - Handle sorting
  - Render feedback items
- [ ] Design feedback item card:
  - Type badge dengan icon dan color
  - Feel level indicator (stars/emoji)
  - Content text (truncate jika terlalu panjang)
  - Author name dan relative timestamp ("2 hours ago")
  - Expand button untuk long content
- [ ] Add filter tabs:
  - All Feedbacks
  - 🔥 Roastings
  - 🎉 Tostings
  - Show count untuk each tab
- [ ] Add sorting dropdown:
  - Latest First
  - Oldest First
  - Highest Level
  - Lowest Level
- [ ] Implement infinite scroll atau "Load More" button
- [ ] Add empty state dengan appropriate message
- [ ] Create `feedback-list.css` dengan attractive styling

**Acceptance Criteria:**

- Feedbacks displayed clearly
- Filtering works smoothly
- Sorting functional
- Pagination/infinite scroll works
- Empty state handled
- Responsive design

**Dependencies:** Issue #F2, Issue #F8

**Estimated Time:** 5-6 hours

---

## UI/UX Enhancement Issues

### Issue #F10: Responsive Design & Mobile Optimization

**Label:** `ui`, `responsive`, `high-priority`  
**Assignee:** Frontend Developer

**Deskripsi:**
Ensure semua pages fully responsive dan optimized untuk mobile devices.

**Tasks:**

- [ ] Test all pages pada berbagai screen sizes:
  - Mobile: 320px - 767px
  - Tablet: 768px - 1023px
  - Desktop: 1024px+
- [ ] Fix layout issues:
  - Navigation collapse ke hamburger menu
  - Grid layouts adjust columns
  - Forms full-width pada mobile
  - Buttons appropriately sized untuk touch
- [ ] Optimize images:
  - Lazy loading untuk images
  - Responsive images (srcset)
  - Proper aspect ratios
- [ ] Test touch interactions:
  - Tap targets minimum 44x44px
  - Swipe gestures (optional)
  - No hover-only interactions
- [ ] Test text readability:
  - Font sizes appropriate
  - Line heights comfortable
  - Contrast ratios WCAG compliant
- [ ] Test form usability pada mobile:
  - Input types optimized (email, url, number)
  - Virtual keyboard tidak cover fields
  - Submit buttons accessible

**Acceptance Criteria:**

- All pages responsive pada all screen sizes
- No horizontal scrolling
- Touch-friendly interface
- Text readable tanpa zooming
- Forms usable pada mobile
- Performance acceptable pada mobile networks

**Dependencies:** All UI issues (F3-F9)

**Estimated Time:** 6-8 hours

---

### Issue #F11: Loading States & Skeleton Screens

**Label:** `ui`, `ux`, `medium-priority`  
**Assignee:** Frontend Developer

**Deskripsi:**
Implement loading states dan skeleton screens untuk better perceived performance.

**Tasks:**

- [ ] Create `loading-skeleton.css`:
  - Skeleton untuk creation cards
  - Skeleton untuk feedback items
  - Skeleton untuk detail page sections
  - Pulsing/shimmer animation
- [ ] Add loading states ke all API calls:
  - Show skeleton saat fetching creations list
  - Show skeleton saat loading creation detail
  - Show spinner saat submitting forms
  - Show inline loading untuk load more
- [ ] Create `LoadingSpinner` component:
  - Small spinner untuk buttons
  - Large spinner untuk full page
  - Overlay spinner untuk modals
- [ ] Add loading text/messages:
  - "Loading creations..."
  - "Submitting your creation..."
  - "Posting your feedback..."
- [ ] Implement timeout handling:
  - Show error jika loading > 10 seconds
  - Retry button

**Acceptance Criteria:**

- Loading states visible untuk all async operations
- Skeleton screens match actual content layout
- Smooth transitions from loading to loaded
- Timeout errors handled
- No jarring layout shifts

**Dependencies:** All feature issues

**Estimated Time:** 4-5 hours

---

### Issue #F12: Toast Notifications & User Feedback

**Label:** `ui`, `ux`, `medium-priority`  
**Assignee:** Frontend Developer

**Deskripsi:**
Implement toast notification system untuk user feedback (success, error, info).

**Tasks:**

- [ ] Create `toast-notification.js`:
  - Toast component dengan types: success, error, warning, info
  - Auto-dismiss after 3-5 seconds
  - Manual dismiss button
  - Stack multiple toasts
  - Position: top-right atau bottom-right
- [ ] Create `toast.css`:
  - Different colors per type
  - Slide-in animation
  - Icons untuk each type
  - Responsive positioning
- [ ] Integrate toast notifications:
  - Success: "Creation submitted!", "Feedback posted!", "Update saved!"
  - Error: "Failed to load", "Submission failed", "Network error"
  - Info: "Copying link...", "Redirecting..."
- [ ] Add accessibility:
  - ARIA live regions
  - Screen reader announcements
  - Keyboard dismissible
- [ ] Test pada various scenarios

**Acceptance Criteria:**

- Toast notifications appear untuk important actions
- Appropriate messages dan styling
- Auto-dismiss works
- Multiple toasts handled well
- Accessible untuk screen readers

**Dependencies:** None (can be parallel)

**Estimated Time:** 3-4 hours

---

### Issue #F13: Error Pages (404, 500)

**Label:** `ui`, `error-handling`, `medium-priority`  
**Assignee:** Frontend Developer

**Deskripsi:**
Create custom error pages dengan helpful messages dan navigation.

**Tasks:**

- [ ] Create `ErrorController`:
  - Handle 404 Not Found
  - Handle 500 Internal Server Error
  - Handle network errors
- [ ] Create `404.html`:
  - Friendly message: "Oops! Creation not found"
  - Illustration atau emoji
  - Link back to homepage
  - Search bar (optional)
  - List of popular creations (optional)
- [ ] Create `500.html`:
  - Error message: "Something went wrong"
  - Friendly explanation
  - Retry button
  - Contact support link
- [ ] Create `error.css` dengan attractive styling
- [ ] Add error tracking (optional):
  - Log errors ke console
  - Send error reports ke backend

**Acceptance Criteria:**

- Error pages friendly dan helpful
- Navigation provided untuk recovery
- Consistent dengan site design
- Error tracking implemented (if applicable)

**Dependencies:** Issue #F3

**Estimated Time:** 2-3 hours

---

## Advanced Features Issues

### Issue #F14: Search & Filter Functionality

**Label:** `feature`, `search`, `medium-priority`  
**Assignee:** Frontend Developer

**Deskripsi:**
Implement search dan advanced filtering untuk creations.

**Tasks:**

- [ ] Add search bar to homepage:
  - Search by title atau owner name
  - Real-time search (debounced)
  - Search suggestions (optional)
  - Clear button
- [ ] Add filter options:
  - Filter by date range
  - Filter by feedback count (most/least roasted)
  - Filter by average rating
- [ ] Implement filter UI:
  - Dropdown atau sidebar filters
  - Active filters displayed as chips/badges
  - Clear all filters button
- [ ] Update URL dengan search/filter params (optional):
  - Enables sharing filtered results
  - Browser back button works
- [ ] Show results count: "Showing 24 of 156 creations"
- [ ] Add "no results" state dengan suggestions

**Acceptance Criteria:**

- Search works dengan real-time results
- Filters functional dan combinable
- URL params update (if implemented)
- Performance acceptable (debouncing)
- Clear UI untuk active filters

**Dependencies:** Issue #F4

**Estimated Time:** 5-6 hours

---

### Issue #F15: Statistics Dashboard Page

**Label:** `feature`, `statistics`, `low-priority`  
**Assignee:** Frontend Developer

**Deskripsi:**
Create dashboard page untuk view overall platform statistics.

**Tasks:**

- [ ] Create `StatisticsController`:
  - `GET /statistics` → render statistics page
  - Aggregate data dari API
- [ ] Create `statistics.html`:
  - Total creations count
  - Total feedbacks count
  - Roasting vs Tosting ratio (pie chart)
  - Most roasted creation
  - Most tosted creation
  - Recent activity feed
  - Trending creations
- [ ] Add data visualizations:
  - Use Chart.js atau similar library
  - Bar charts untuk comparisons
  - Line charts untuk trends over time
  - Donut charts untuk ratios
- [ ] Make dashboard interactive:
  - Clickable elements navigate to details
  - Date range selector
  - Refresh button
- [ ] Create `statistics.css` dengan dashboard styling

**Acceptance Criteria:**

- Dashboard displays meaningful statistics
- Charts interactive dan clear
- Data accurate
- Responsive layout
- Performance acceptable

**Dependencies:** Issue #F2, Issue #F3

**Estimated Time:** 6-8 hours

---

### Issue #F16: User Preferences & Local Storage

**Label:** `feature`, `preferences`, `low-priority`  
**Assignee:** Frontend Developer

**Deskripsi:**
Implement user preferences dengan local storage untuk better UX.

**Tasks:**

- [ ] Create `PreferencesService.js`:
  - Save/load dari localStorage
  - Default values
  - Clear preferences method
- [ ] Implement preferences:
  - Remember author name untuk feedbacks
  - Remember sort preference
  - Remember view preference (grid/list)
  - Theme preference (optional: light/dark mode)
  - Language preference (optional)
- [ ] Add preferences UI:
  - Settings icon dalam navigation
  - Settings modal atau page
  - Toggle switches untuk options
  - Save button
- [ ] Apply preferences:
  - Auto-fill author name dalam feedback forms
  - Apply default sort pada page load
  - Apply view preference
  - Apply theme
- [ ] Add export/import preferences (optional)

**Acceptance Criteria:**

- Preferences saved correctly
- Auto-applied on page load
- Settings UI accessible
- Privacy-conscious (no sensitive data)

**Dependencies:** Issue #F3

**Estimated Time:** 3-4 hours

---

### Issue #F17: Social Sharing Features

**Label:** `feature`, `social`, `low-priority`  
**Assignee:** Frontend Developer

**Deskripsi:**
Add social sharing capabilities untuk creations.

**Tasks:**

- [ ] Add share buttons ke creation detail page:
  - Copy link button
  - Twitter share
  - Facebook share
  - LinkedIn share (optional)
  - WhatsApp share (mobile)
- [ ] Implement copy to clipboard:
  - Copy creation URL
  - Show "Copied!" feedback
  - Fallback untuk older browsers
- [ ] Add Open Graph meta tags:
  - Dynamic OG tags based on creation
  - OG image (creation cover)
  - OG title, description
- [ ] Add Twitter Card meta tags
- [ ] Create share modal dengan preview
- [ ] Track share events (optional analytics)

**Acceptance Criteria:**

- Share buttons functional
- Copy to clipboard works
- Social previews look good
- Mobile sharing works (native share API)

**Dependencies:** Issue #F5

**Estimated Time:** 3-4 hours

---

## Testing & Quality Assurance Issues

### Issue #F18: Cross-Browser Testing

**Label:** `testing`, `compatibility`, `high-priority`  
**Assignee:** QA / Frontend Developer

**Deskripsi:**
Test application across different browsers dan fix compatibility issues.

**Tasks:**

- [ ] Test pada major browsers:
  - Chrome (latest)
  - Firefox (latest)
  - Safari (latest)
  - Edge (latest)
- [ ] Test pada older versions:
  - Chrome -2 versions
  - Firefox -2 versions
  - Safari -1 version
- [ ] Test pada mobile browsers:
  - Chrome Mobile
  - Safari iOS
  - Samsung Internet
- [ ] Document compatibility issues:
  - CSS inconsistencies
  - JavaScript errors
  - Layout problems
  - Feature support
- [ ] Fix critical issues:
  - Add polyfills jika needed
  - Add vendor prefixes
  - Provide fallbacks
- [ ] Add browser detection dan warnings (if needed)

**Acceptance Criteria:**

- Application works pada all major browsers
- No critical bugs pada tested browsers
- Graceful degradation untuk older browsers
- Compatibility documented

**Dependencies:** All UI issues

**Estimated Time:** 4-6 hours

---

### Issue #F19: Accessibility (A11y) Audit & Fixes

**Label:** `testing`, `accessibility`, `high-priority`  
**Assignee:** Frontend Developer

**Deskripsi:**
Ensure application accessible untuk users dengan disabilities.

**Tasks:**

- [ ] Run accessibility audit tools:
  - Chrome Lighthouse
  - WAVE (Web Accessibility Evaluation Tool)
  - axe DevTools
- [ ] Fix issues found:
  - Add ARIA labels
  - Improve heading hierarchy
  - Add alt text untuk images
  - Fix color contrast issues
  - Add focus indicators
  - Fix keyboard navigation
- [ ] Test dengan screen readers:
  - NVDA (Windows)
  - JAWS (Windows)
  - VoiceOver (macOS/iOS)
- [ ] Ensure keyboard navigation:
  - All interactive elements focusable
  - Logical tab order
  - Skip links untuk navigation
  - No keyboard traps
- [ ] Add accessibility statement page (optional)
- [ ] Document accessibility features

**Acceptance Criteria:**

- WCAG 2.1 Level AA compliance (minimum)
- Screen reader friendly
- Keyboard navigable
- Color contrast passed
- No critical accessibility errors

**Dependencies:** All UI issues

**Estimated Time:** 6-8 hours

---

### Issue #F20: Performance Optimization

**Label:** `optimization`, `performance`, `medium-priority`  
**Assignee:** Frontend Developer

**Deskripsi:**
Optimize frontend performance untuk faster load times.

**Tasks:**

- [ ] Run performance audits:
  - Chrome Lighthouse
  - WebPageTest
  - Measure key metrics (FCP, LCP, TTI, CLS)
- [ ] Optimize assets:
  - Minify CSS dan JavaScript
  - Compress images (use WebP format)
  - Use CDN untuk external libraries
  - Enable browser caching
- [ ] Optimize JavaScript:
  - Remove unused code
  - Split code (if using bundler)
  - Defer non-critical scripts
  - Use async loading
- [ ] Optimize CSS:
  - Remove unused styles
  - Critical CSS inline
  - Load fonts efficiently
- [ ] Optimize API calls:
  - Implement debouncing/throttling
  - Cache API responses
  - Reduce payload size
- [ ] Measure improvement dan document

**Acceptance Criteria:**

- Lighthouse score > 90
- First Contentful Paint < 2s
- Time to Interactive < 3s
- No layout shifts (CLS = 0)
- Improvement documented

**Dependencies:** All feature issues

**Estimated Time:** 5-6 hours

---

### Issue #F21: End-to-End Testing

**Label:** `testing`, `e2e`, `medium-priority`  
**Assignee:** QA / Frontend Developer

**Deskripsi:**
Create end-to-end tests untuk critical user flows.

**Tasks:**

- [ ] Choose E2E testing framework:
  - Playwright (recommended)
  - Cypress
  - Selenium
- [ ] Setup testing environment:
  - Install dependencies
  - Configure test runner
  - Setup test data
- [ ] Write test scenarios:
  - User can view list of creations
  - User can view creation details
  - User can create new creation
  - User can submit feedback (roasting)
  - User can submit feedback (tosting)
  - User can filter feedbacks
  - User can search creations
  - Error handling works correctly
- [ ] Create test utilities:
  - Page objects
  - Test helpers
  - Mock data generators
- [ ] Run tests in CI (optional)
- [ ] Document test coverage

**Acceptance Criteria:**

- Critical flows covered dengan E2E tests
- Tests run reliably
- Tests documented
- CI integration (optional)

**Dependencies:** All feature issues

**Estimated Time:** 8-10 hours

---

## Documentation Issues

### Issue #F22: Frontend Documentation

**Label:** `documentation`, `medium-priority`  
**Assignee:** Frontend Lead

**Deskripsi:**
Create comprehensive documentation untuk frontend codebase.

**Tasks:**

- [ ] Create `FRONTEND_README.md`:
  - Project overview
  - Technology stack
  - Project structure explanation
  - Setup instructions
  - Development workflow
  - Build dan deployment
  - Troubleshooting
- [ ] Document components:
  - Component purpose
  - Props/parameters
  - Usage examples
  - Styling guidelines
- [ ] Document JavaScript modules:
  - Module purpose
  - Public API
  - Usage examples
- [ ] Create style guide:
  - Color palette
  - Typography scale
  - Spacing system
  - Component patterns
- [ ] Document API integration:
  - How to add new API calls
  - Error handling patterns
  - Response mapping
- [ ] Add code comments untuk complex logic
- [ ] Create contributing guidelines

**Acceptance Criteria:**

- Documentation comprehensive
- Easy untuk new developers
- Examples provided
- Up to date dengan code

**Dependencies:** All implementation issues

**Estimated Time:** 4-5 hours

---

### Issue #F23: User Guide & Help Content

**Label:** `documentation`, `content`, `low-priority`  
**Assignee:** Frontend Developer / Content Writer

**Deskripsi:**
Create user-facing help content dan tutorials.

**Tasks:**

- [ ] Create "About" page:
  - What is Roasted Arena?
  - How it works
  - Benefits
  - Team information (optional)
- [ ] Create "How to Use" page:
  - How to submit a creation
  - How to give feedback
  - Understanding roasting vs tosting
  - Tips for constructive feedback
- [ ] Create FAQ page:
  - Common questions
  - Troubleshooting
  - Contact information
- [ ] Add tooltips/help text:
  - Form field explanations
  - Feature descriptions
  - Contextual help
- [ ] Add onboarding tour (optional):
  - First-time user guide
  - Feature highlights
  - Can be skipped
- [ ] Create video tutorials (optional)

**Acceptance Criteria:**

- Help content clear dan helpful
- FAQ covers common questions
- Onboarding improves new user experience
- Content professionally written

**Dependencies:** All feature issues

**Estimated Time:** 4-6 hours

---

## Summary

**Total Frontend Issues:** 23 (F1-F23)  
**Estimated Total Time:** 115-145 hours (approx. 3-4 weeks dengan team of 3-4 frontend developers)

### Priority Breakdown:

- **High Priority:** 8 issues (critical features)
- **Medium Priority:** 10 issues (important features)
- **Low Priority:** 5 issues (enhancements)

### Suggested Team Assignment:

1. **Frontend Lead** (Senior): Issues #F1, #F2, #F3, #F10, #F22
2. **Frontend Developer 1** (UI focused): Issues #F4, #F5, #F8, #F11, #F12, #F13
3. **Frontend Developer 2** (Features focused): Issues #F6, #F7, #F9, #F14, #F16
4. **Frontend Developer 3** (Polish focused): Issues #F15, #F17, #F20, #F23
5. **QA / All Team**: Issues #F18, #F19, #F21

### Development Phases:

**Phase 1 - Foundation (Week 1):**

- Issues #F1, #F2, #F3 (Setup & Base Layout)
- Issues #F4, #F5 (Core viewing features)

**Phase 2 - Core Features (Week 2):**

- Issues #F6, #F7 (Creation management)
- Issues #F8, #F9 (Feedback features)
- Issues #F11, #F12 (UX enhancements)

**Phase 3 - Advanced Features (Week 3):**

- Issues #F10 (Responsive design)
- Issues #F13, #F14 (Additional features)
- Issues #F18, #F19 (Testing & Accessibility)

**Phase 4 - Polish & Launch (Week 4):**

- Issues #F15, #F16, #F17 (Nice-to-have features)
- Issues #F20, #F21 (Performance & E2E testing)
- Issues #F22, #F23 (Documentation)

---

## Integration with Backend

### Backend Dependencies:

- Backend issues #1-7 harus selesai sebelum frontend bisa fully functional
- Frontend bisa develop dengan mock data sementara backend belum ready
- Coordinate dengan backend team untuk API contract adherence

### Testing Integration:

- Test dengan backend pada development environment
- Ensure CORS configuration correct (Backend Issue #2)
- Validate API responses match documentation
- Test error scenarios dengan backend team

### Deployment Coordination:

- Frontend deployment tergantung backend availability
- Setup proper environment variables untuk API URLs
- Coordinate release schedule dengan backend team

---

## Notes

### Development Best Practices:

- Commit often dengan descriptive messages
- Code review sebelum merge
- Keep components small dan reusable
- Write clean, maintainable code
- Follow consistent naming conventions
- Test pada various devices dan browsers regularly

### Design Principles:

- Mobile-first approach
- Progressive enhancement
- Graceful degradation
- Accessibility first
- Performance conscious
- User-centered design

### Communication:

- Daily standups untuk sync progress
- Demo features ketika selesai
- Ask questions jika API unclear
- Report bugs immediately
- Share knowledge dengan team
