-- Seed data for MySQL Database
-- Insert sample users
INSERT INTO users (first_name, last_name, email, department, created_at, updated_at) VALUES
('John', 'Doe', 'john.doe@example.com', 'Engineering', NOW(), NOW()),
('Jane', 'Smith', 'jane.smith@example.com', 'Marketing', NOW(), NOW()),
('Bob', 'Johnson', 'bob.johnson@example.com', 'Engineering', NOW(), NOW()),
('Alice', 'Williams', 'alice.williams@example.com', 'Sales', NOW(), NOW()),
('Charlie', 'Brown', 'charlie.brown@example.com', 'HR', NOW(), NOW());

-- Insert sample todos for users
INSERT INTO todos (title, description, completed, user_id, created_at, updated_at) VALUES
-- John Doe's todos (user_id = 1)
('Setup development environment', 'Install Java, Maven, and IDE', true, 1, NOW(), NOW()),
('Review pull requests', 'Review PRs from team members', false, 1, NOW(), NOW()),
('Write unit tests', 'Add tests for user service', false, 1, NOW(), NOW()),

-- Jane Smith's todos (user_id = 2)
('Create marketing campaign', 'Plan Q4 marketing strategy', false, 2, NOW(), NOW()),
('Update website content', 'Refresh homepage and product pages', true, 2, NOW(), NOW()),
('Social media posts', 'Schedule posts for next week', false, 2, NOW(), NOW()),

-- Bob Johnson's todos (user_id = 3)
('Fix authentication bug', 'Resolve login timeout issue', true, 3, NOW(), NOW()),
('Database optimization', 'Optimize slow queries', false, 3, NOW(), NOW()),
('Code review', 'Review new feature implementation', false, 3, NOW(), NOW()),

-- Alice Williams's todos (user_id = 4)
('Follow up with leads', 'Contact potential clients', false, 4, NOW(), NOW()),
('Prepare sales presentation', 'Create Q4 sales deck', false, 4, NOW(), NOW()),
('Update CRM', 'Log all customer interactions', true, 4, NOW(), NOW()),

-- Charlie Brown's todos (user_id = 5)
('Conduct interviews', 'Interview candidates for developer position', false, 5, NOW(), NOW()),
('Update employee handbook', 'Add remote work policies', false, 5, NOW(), NOW()),

-- Unassigned todos (no user)
('General office maintenance', 'Schedule cleaning service', false, NULL, NOW(), NOW()),
('Server backup', 'Verify automated backups are working', true, NULL, NOW(), NOW());
