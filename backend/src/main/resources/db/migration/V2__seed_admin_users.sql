INSERT INTO users (username, email, password_hash, provider)
VALUES
    ('admin', 'admin@authnz.local', '$2y$10$a5MAiAcS9nKwSrjQDVM8c.b7Il0rDplQBstqFDQhcGUd1T3bK5Y.W', 'LOCAL'),
    ('super', 'super@authnz.local', '$2y$10$7zpJGIAsEtpP4iEfofiYO.9jj2tTi5KQvvV6SrVuKJ5NYUtCNXhWi', 'LOCAL');

INSERT INTO user_roles (user_id, role)
SELECT id, 'ADMIN' FROM users WHERE username = 'admin';

INSERT INTO user_roles (user_id, role)
SELECT id, 'SUPER_ADMIN' FROM users WHERE username = 'super';
