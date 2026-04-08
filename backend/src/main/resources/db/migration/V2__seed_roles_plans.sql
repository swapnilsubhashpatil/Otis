INSERT INTO roles (name) VALUES ('ROLE_MEMBER') ON CONFLICT DO NOTHING;
INSERT INTO roles (name) VALUES ('ROLE_ADMIN') ON CONFLICT DO NOTHING;

INSERT INTO membership_plans (name, duration_days, price, description)
VALUES ('Student Basic', 180, 299.00, '6-month student plan')
ON CONFLICT (name) DO NOTHING;

INSERT INTO membership_plans (name, duration_days, price, description)
VALUES ('Professional Plus', 365, 999.00, '1-year professional plan')
ON CONFLICT (name) DO NOTHING;

INSERT INTO interests (name) VALUES ('Computer Science') ON CONFLICT DO NOTHING;
INSERT INTO interests (name) VALUES ('Data Science') ON CONFLICT DO NOTHING;
INSERT INTO interests (name) VALUES ('Finance') ON CONFLICT DO NOTHING;
INSERT INTO interests (name) VALUES ('Literature') ON CONFLICT DO NOTHING;
INSERT INTO interests (name) VALUES ('Design') ON CONFLICT DO NOTHING;
