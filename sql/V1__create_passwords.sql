CREATE TABLE passwords (
  id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  name        VARCHAR(255) NOT NULL,
  url         VARCHAR(255),
  username    VARCHAR(255),
  password    VARCHAR(255) NOT NULL,
  created_at  TIMESTAMP DEFAULT now()
);
