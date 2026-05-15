CREATE TABLE passwords (
  id         UUID    PRIMARY KEY DEFAULT gen_random_uuid(),
  password_name VARCHAR(255) NOT NULL,
  login      VARCHAR(255) NOT NULL,
  password   VARCHAR(255) NOT NULL,
  comment    VARCHAR(255),
  is_active  BOOLEAN NOT NULL DEFAULT true,
  created_at TIMESTAMP    NOT NULL DEFAULT now()
);

-- только один активный пароль на логин
CREATE UNIQUE INDEX ON passwords (login, password_name) WHERE is_active = true;
