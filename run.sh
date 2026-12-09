#!/bin/bash
# Runs the Amper command with the variables from .env, in one step.
# Usage:  ./run.sh run      (start the server)
#         ./run.sh test     (run the tests)
#         ./run.sh build    (compile only)
# The script works from any shell (also fish), because it runs its own bash.
set -euo pipefail
cd "$(dirname "$0")"

if [ $# -eq 0 ]; then
    echo "Usage: ./run.sh run|test|build" >&2
    exit 1
fi
if [ ! -f .env ]; then
    echo "No .env found. Copy .env.example to .env and fill in the values first." >&2
    exit 1
fi

# Export every variable in .env for the Amper command that follows.
set -a
. ./.env
set +a

# The server port must be set; without it the server does not start.
: "${APP_PORT:?APP_PORT is missing in .env (for example APP_PORT=9876)}"
echo "Server port: ${APP_PORT}"

exec ./kotlin "$@"
