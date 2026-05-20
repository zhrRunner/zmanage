INSERT INTO users (username, password, display_name)
SELECT 'admin', 'admin123', '管理员'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');
