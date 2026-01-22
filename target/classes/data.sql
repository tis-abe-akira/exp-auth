-- Insert Users
INSERT INTO users (user_id, username, role) VALUES 
('admin-user', 'Admin User', 'ADMIN'),
('owner-user', 'Owner User', 'OWNER'),
('dev-user', 'Developer User', 'DEVELOPER');

-- Insert Groups
INSERT INTO groups (name, description) VALUES 
('Engineering', 'Engineering team group'),
('Marketing', 'Marketing team group');

-- Insert Repositories
INSERT INTO repositories (group_id, name, description) VALUES 
(1, 'backend-api', 'Backend REST API repository'),
(1, 'frontend-app', 'Frontend application repository'),
(2, 'marketing-site', 'Marketing website repository'),
(2, 'analytics-dashboard', 'Analytics dashboard repository');

-- Assign Owner to Engineering group
INSERT INTO user_groups (user_id, group_id) VALUES 
(2, 1); -- owner-user -> Engineering

-- Assign Developer to specific repositories in Engineering group
INSERT INTO user_repositories (user_id, repository_id) VALUES 
(3, 1), -- dev-user -> backend-api
(3, 2); -- dev-user -> frontend-app
