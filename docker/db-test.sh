
#!/usr/bin/env sh
# Ensure the test database exists even when PostgreSQL reuses an old volume.
set -eu

POSTGRES_USER="${POSTGRES_USER:-kalenderMaster}"
POSTGRES_DB="${POSTGRES_DB:-KAW_APP}"
TEST_DATABASE="${TEST_DATABASE:-KAW_TEST}"

# Wait until the database container accepts connections.
until docker compose exec -T postgres-db pg_isready -U "$POSTGRES_USER" -d "$POSTGRES_DB" >/dev/null 2>&1; do
    sleep 1
done

# The PostgreSQL init directory only runs for a newly-created data volume.
# Create the test database explicitly and idempotently on every test setup.
DATABASE_EXISTS=$(docker compose exec -T postgres-db \
    psql -U "$POSTGRES_USER" -d "$POSTGRES_DB" -tAc \
    "SELECT 1 FROM pg_database WHERE datname = '$TEST_DATABASE'")

if [ "$(printf '%s' "$DATABASE_EXISTS" | tr -d '[:space:]')" != "1" ]; then
    echo "Creating test database $TEST_DATABASE..."
    docker compose exec -T postgres-db createdb -U "$POSTGRES_USER" "$TEST_DATABASE"
else
    echo "Test database $TEST_DATABASE already exists."
fi
