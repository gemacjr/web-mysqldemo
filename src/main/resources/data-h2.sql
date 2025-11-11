-- Seed data for H2 Database
-- Insert sample users
INSERT INTO users (first_name, last_name, email, department, created_at, updated_at) VALUES
('John', 'Doe', 'john.doe@example.com', 'Engineering', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Jane', 'Smith', 'jane.smith@example.com', 'Marketing', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Bob', 'Johnson', 'bob.johnson@example.com', 'Engineering', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Alice', 'Williams', 'alice.williams@example.com', 'Sales', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Charlie', 'Brown', 'charlie.brown@example.com', 'HR', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert sample todos for users
INSERT INTO todos (title, description, completed, user_id, created_at, updated_at) VALUES
-- John Doe's todos (user_id = 1)
('Setup development environment', 'Install Java, Maven, and IDE', true, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Review pull requests', 'Review PRs from team members', false, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Write unit tests', 'Add tests for user service', false, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

-- Jane Smith's todos (user_id = 2)
('Create marketing campaign', 'Plan Q4 marketing strategy', false, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Update website content', 'Refresh homepage and product pages', true, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Social media posts', 'Schedule posts for next week', false, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

-- Bob Johnson's todos (user_id = 3)
('Fix authentication bug', 'Resolve login timeout issue', true, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Database optimization', 'Optimize slow queries', false, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Code review', 'Review new feature implementation', false, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

-- Alice Williams's todos (user_id = 4)
('Follow up with leads', 'Contact potential clients', false, 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Prepare sales presentation', 'Create Q4 sales deck', false, 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Update CRM', 'Log all customer interactions', true, 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

-- Charlie Brown's todos (user_id = 5)
('Conduct interviews', 'Interview candidates for developer position', false, 5, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Update employee handbook', 'Add remote work policies', false, 5, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

-- Unassigned todos (no user)
('General office maintenance', 'Schedule cleaning service', false, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Server backup', 'Verify automated backups are working', true, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
