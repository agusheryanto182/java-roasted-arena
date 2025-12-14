-- Dummy Data Seed Script for Roasted Arena
-- Run this script manually if you want to seed data via SQL
-- Note: Adjust IDs and timestamps as needed

-- Clear existing data
-- DELETE FROM feedbacks;
-- DELETE FROM creations;

-- Insert sample creations
INSERT INTO creations (owner_name, title, description, cover, link, created_at) VALUES
('John Doe', 'Modern Website Design', 'A clean and modern design with focus on user experience and accessibility.', 'https://images.unsplash.com/photo-1498050108023-c5249f4df085', 'https://example.com/project-1', NOW()),
('Jane Smith', 'Mobile App UI/UX', 'Innovative interface with smooth animations and intuitive navigation.', 'https://images.unsplash.com/photo-1460925895917-afdab827c52f', 'https://example.com/project-2', NOW()),
('Bob Wilson', 'E-Commerce Platform', 'Feature-rich platform with comprehensive functionality and beautiful aesthetics.', 'https://images.unsplash.com/photo-1487058792275-0ad4aaf24ca7', NULL, NOW()),
('Alice Johnson', 'Social Media Dashboard', 'Minimalist approach with emphasis on content and readability.', NULL, 'https://example.com/project-4', NOW()),
('Charlie Brown', 'Portfolio Website', 'Bold design with vibrant colors and engaging visual elements.', 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d', 'https://example.com/project-5', NOW()),
('Diana Prince', 'Blog Template', 'Professional layout perfect for business and corporate use.', NULL, NULL, NOW()),
('Eve Martinez', 'Landing Page Design', 'Creative and unique design that stands out from the crowd.', 'https://images.unsplash.com/photo-1558655146-d09347e92766', 'https://example.com/project-7', NOW()),
('Frank Garcia', 'Admin Panel Interface', 'User-friendly interface with seamless interaction patterns.', NULL, 'https://example.com/project-8', NOW()),
('Grace Lee', 'Restaurant Website', 'Responsive design that works flawlessly across all devices.', 'https://images.unsplash.com/photo-1498050108023-c5249f4df085', NULL, NOW()),
('Henry Chen', 'Fitness App Mockup', 'Contemporary style with attention to detail and polish.', 'https://images.unsplash.com/photo-1460925895917-afdab827c52f', 'https://example.com/project-10', NOW());

-- Insert sample feedbacks for Creation ID 1
INSERT INTO feedbacks (creation_id, type, feel_level, content, author_name, ip_address, client_token, created_at) VALUES
(1, 'ROASTING', 3, 'The color scheme is quite outdated. Consider using more modern palettes.', 'Design Critic', '192.168.1.100', 'token-001', NOW()),
(1, 'TOSTING', 5, 'Absolutely stunning design! The attention to detail is remarkable.', 'Happy User', '192.168.1.101', 'token-002', NOW()),
(1, 'ROASTING', 4, 'Navigation is confusing. Users might struggle to find what they need.', 'UX Expert', '192.168.1.102', 'token-003', NOW()),
(1, 'TOSTING', 4, 'Love the color palette! It''s modern and visually appealing.', 'Creative Director', '192.168.1.103', 'token-004', NOW());

-- Insert sample feedbacks for Creation ID 2
INSERT INTO feedbacks (creation_id, type, feel_level, content, author_name, ip_address, client_token, created_at) VALUES
(2, 'TOSTING', 5, 'Navigation is intuitive and smooth. Great user experience!', 'Product Manager', '192.168.1.104', 'token-005', NOW()),
(2, 'ROASTING', 2, 'Typography choices need improvement. Font sizes are inconsistent.', 'Frontend Dev', '192.168.1.105', 'token-006', NOW()),
(2, 'TOSTING', 4, 'The typography is perfect. Very readable and professional.', 'UI Designer', '192.168.1.106', 'token-007', NOW()),
(2, 'ROASTING', 3, 'Too much white space. The layout feels empty and unfinished.', 'Design Critic', '192.168.1.107', 'token-008', NOW()),
(2, 'TOSTING', 5, 'Excellent use of white space. The layout breathes beautifully.', 'Industry Professional', '192.168.1.108', 'token-009', NOW());

-- Insert sample feedbacks for Creation ID 3
INSERT INTO feedbacks (creation_id, type, feel_level, content, author_name, ip_address, client_token, created_at) VALUES
(3, 'ROASTING', 4, 'Performance is sluggish. Page load times need optimization.', 'Tech Enthusiast', '192.168.1.109', 'token-010', NOW()),
(3, 'TOSTING', 5, 'Performance is outstanding! Lightning fast load times.', 'Web Developer', '192.168.1.110', 'token-011', NOW()),
(3, 'ROASTING', 3, 'Mobile responsiveness is broken. Half the content is cut off.', 'UX Expert', '192.168.1.111', 'token-012', NOW()),
(3, 'TOSTING', 4, 'Mobile version looks amazing! Truly responsive design.', 'Digital Artist', '192.168.1.112', 'token-013', NOW());

-- Insert sample feedbacks for Creation ID 4
INSERT INTO feedbacks (creation_id, type, feel_level, content, author_name, ip_address, client_token, created_at) VALUES
(4, 'TOSTING', 5, 'Clean and minimalist. Exactly what modern design should be.', 'Brand Strategist', '192.168.1.113', 'token-014', NOW()),
(4, 'ROASTING', 2, 'The design feels cluttered. Less is more in this case.', 'Design Critic', '192.168.1.114', 'token-015', NOW()),
(4, 'TOSTING', 4, 'Accessibility is top-notch. Everyone can use this easily.', 'Happy User', '192.168.1.115', 'token-016', NOW());

-- Insert sample feedbacks for Creation ID 5
INSERT INTO feedbacks (creation_id, type, feel_level, content, author_name, ip_address, client_token, created_at) VALUES
(5, 'ROASTING', 3, 'Accessibility issues detected. Not all users can interact properly.', 'UX Expert', '192.168.1.116', 'token-017', NOW()),
(5, 'TOSTING', 5, 'Cohesive design throughout. Every element works together perfectly.', 'Creative Director', '192.168.1.117', 'token-018', NOW()),
(5, 'ROASTING', 4, 'Inconsistent design language. Some sections don''t match the theme.', 'Frontend Dev', '192.168.1.118', 'token-019', NOW()),
(5, 'TOSTING', 4, 'Love the attention to detail in every component!', 'UI Designer', '192.168.1.119', 'token-020', NOW()),
(5, 'TOSTING', 5, 'This is exactly what I was looking for. Perfect!', 'Product Manager', '192.168.1.120', 'token-021', NOW());

-- Insert sample feedbacks for Creation ID 6
INSERT INTO feedbacks (creation_id, type, feel_level, content, author_name, ip_address, client_token, created_at) VALUES
(6, 'ROASTING', 2, 'The user flow is complicated. Simplification would help a lot.', 'Design Critic', '192.168.1.121', 'token-022', NOW()),
(6, 'TOSTING', 4, 'Great structure and organization. Easy to navigate.', 'Happy User', '192.168.1.122', 'token-023', NOW()),
(6, 'ROASTING', 3, 'Color contrast needs work for better readability.', 'UX Expert', '192.168.1.123', 'token-024', NOW());

-- Insert sample feedbacks for Creation ID 7
INSERT INTO feedbacks (creation_id, type, feel_level, content, author_name, ip_address, client_token, created_at) VALUES
(7, 'TOSTING', 5, 'Incredible work! This sets a new standard.', 'Industry Professional', '192.168.1.124', 'token-025', NOW()),
(7, 'TOSTING', 4, 'Very impressed with the overall quality.', 'Tech Enthusiast', '192.168.1.125', 'token-026', NOW()),
(7, 'ROASTING', 3, 'Some sections could use better visual hierarchy.', 'Design Critic', '192.168.1.126', 'token-027', NOW()),
(7, 'TOSTING', 5, 'Best design I''ve seen in a while!', 'Web Developer', '192.168.1.127', 'token-028', NOW());

-- Insert sample feedbacks for Creation ID 8
INSERT INTO feedbacks (creation_id, type, feel_level, content, author_name, ip_address, client_token, created_at) VALUES
(8, 'ROASTING', 4, 'Loading animations are too slow.', 'Frontend Dev', '192.168.1.128', 'token-029', NOW()),
(8, 'TOSTING', 4, 'Smooth interactions throughout the interface.', 'UI Designer', '192.168.1.129', 'token-030', NOW()),
(8, 'TOSTING', 5, 'Professional and polished. Love it!', 'Brand Strategist', '192.168.1.130', 'token-031', NOW());

-- Insert sample feedbacks for Creation ID 9
INSERT INTO feedbacks (creation_id, type, feel_level, content, author_name, ip_address, client_token, created_at) VALUES
(9, 'TOSTING', 5, 'Perfect for our use case. Exactly what we needed.', 'Product Manager', '192.168.1.131', 'token-032', NOW()),
(9, 'ROASTING', 2, 'Needs more interactive elements.', 'Design Critic', '192.168.1.132', 'token-033', NOW()),
(9, 'TOSTING', 4, 'Well thought out design decisions.', 'Creative Director', '192.168.1.133', 'token-034', NOW()),
(9, 'ROASTING', 3, 'Button styles are inconsistent.', 'UX Expert', '192.168.1.134', 'token-035', NOW());

-- Insert sample feedbacks for Creation ID 10
INSERT INTO feedbacks (creation_id, type, feel_level, content, author_name, ip_address, client_token, created_at) VALUES
(10, 'TOSTING', 5, 'Fantastic work! Will definitely recommend.', 'Happy User', '192.168.1.135', 'token-036', NOW()),
(10, 'TOSTING', 4, 'Modern and clean. Great job!', 'Digital Artist', '192.168.1.136', 'token-037', NOW()),
(10, 'ROASTING', 3, 'Footer section needs redesign.', 'Frontend Dev', '192.168.1.137', 'token-038', NOW()),
(10, 'TOSTING', 5, 'Everything about this is perfect!', 'Industry Professional', '192.168.1.138', 'token-039', NOW()),
(10, 'ROASTING', 4, 'Search functionality could be more prominent.', 'UX Expert', '192.168.1.139', 'token-040', NOW());

-- Verify data
SELECT COUNT(*) as total_creations FROM creations;
SELECT COUNT(*) as total_feedbacks FROM feedbacks;
SELECT type, COUNT(*) as count FROM feedbacks GROUP BY type;

