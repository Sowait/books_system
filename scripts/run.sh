#!/usr/bin/env sh
set -e

CMD="$1"

SCRIPT_DIR=$(cd "$(dirname "$0")" && pwd)

DOCKER_CONFIG="${DOCKER_CONFIG:-$SCRIPT_DIR/.docker}"
export DOCKER_CONFIG
mkdir -p "$DOCKER_CONFIG"

ROOT_DIR=$(cd "$SCRIPT_DIR/.." && pwd)

BACKEND_IMAGE="books-backend:1.0.0"
FRONTEND_IMAGE="books-frontend:1.0.0"
MYSQL_IMAGE="mysql:8.0.33"
TAR_FILE="$SCRIPT_DIR/books-system-images.tar"
NETWORK="books_net"
DB_PORT="${DB_PORT:-3307}"
INIT_SQL="$ROOT_DIR/database/database.sql"

build_images() {
  (cd "$ROOT_DIR/backend" && mvn -DskipTests package)
  docker build -f "$ROOT_DIR/backend/Dockerfile" -t "$BACKEND_IMAGE" "$ROOT_DIR/backend"
  docker build -f "$ROOT_DIR/frontend/Dockerfile" -t "$FRONTEND_IMAGE" "$ROOT_DIR/frontend"
  if ! docker image inspect "$MYSQL_IMAGE" >/dev/null 2>&1; then
    docker pull "$MYSQL_IMAGE"
  fi
}

save_tar() {
  docker save -o "$TAR_FILE" "$BACKEND_IMAGE" "$FRONTEND_IMAGE" "$MYSQL_IMAGE"
}

load_tar() {
  docker load -i "$TAR_FILE"
}

ensure_network() {
  if ! docker network inspect "$NETWORK" >/dev/null 2>&1; then
    docker network create "$NETWORK"
  fi
}

start() {
  ensure_network
  if ! docker ps -a --format '{{.Names}}' | grep -q '^books-mysql$'; then
    docker run -d --name books-mysql --network "$NETWORK" \
      --restart unless-stopped \
      -e MYSQL_ROOT_PASSWORD=12345678 \
      -e MYSQL_DATABASE=books_system \
      -v "$INIT_SQL":/docker-entrypoint-initdb.d/init.sql:ro \
      -p "$DB_PORT":3306 \
      "$MYSQL_IMAGE" --character-set-server=utf8mb4 --collation-server=utf8mb4_unicode_ci --character-set-client-handshake=FALSE
  else
    CURRENT_PORT=$(docker inspect -f '{{range $p,$v := .NetworkSettings.Ports}}{{if eq $p "3306/tcp"}}{{(index $v 0).HostPort}}{{end}}{{end}}' books-mysql 2>/dev/null || true)
    if [ "$CURRENT_PORT" != "$DB_PORT" ]; then
      docker rm -f books-mysql >/dev/null 2>&1 || true
      docker run -d --name books-mysql --network "$NETWORK" \
        --restart unless-stopped \
        -e MYSQL_ROOT_PASSWORD=12345678 \
        -e MYSQL_DATABASE=books_system \
        -v "$INIT_SQL":/docker-entrypoint-initdb.d/init.sql:ro \
        -p "$DB_PORT":3306 \
        "$MYSQL_IMAGE" --character-set-server=utf8mb4 --collation-server=utf8mb4_unicode_ci --character-set-client-handshake=FALSE
  else
    CURRENT_PORT=$(docker inspect -f '{{range $p,$v := .NetworkSettings.Ports}}{{if eq $p "3306/tcp"}}{{(index $v 0).HostPort}}{{end}}{{end}}' books-mysql 2>/dev/null || true)
    if [ "$CURRENT_PORT" != "$DB_PORT" ]; then
      docker rm -f -v books-mysql >/dev/null 2>&1 || true
      docker run -d --name books-mysql --network "$NETWORK" \
        --restart unless-stopped \
        -e MYSQL_ROOT_PASSWORD=12345678 \
        -e MYSQL_DATABASE=books_system \
        -v "$INIT_SQL":/docker-entrypoint-initdb.d/init.sql:ro \
        -p "$DB_PORT":3306 \
        "$MYSQL_IMAGE" --character-set-server=utf8mb4 --collation-server=utf8mb4_unicode_ci --character-set-client-handshake=FALSE
    else
      docker start books-mysql
    fi
  fi
  fi
  until docker exec books-mysql mysqladmin ping -h localhost -p12345678 --silent; do
    sleep 2
  done
  if docker ps -a --format '{{.Names}}' | grep -q '^books-backend$'; then
    CURRENT_DATASOURCE_URL=$(docker inspect -f '{{range .Config.Env}}{{println .}}{{end}}' books-backend | awk -F= '$1=="SPRING_DATASOURCE_URL"{print $2}')
    case "$CURRENT_DATASOURCE_URL" in
      *"jdbc:mysql://books-mysql:3306/"*) ;;
      *)
        docker rm -f books-backend >/dev/null 2>&1 || true
        ;;
    esac
  fi
  if docker ps -a --format '{{.Names}}' | grep -q '^books-backend$'; then
    HAS_BACKEND_ALIAS=$(docker inspect -f '{{range $k,$v := .NetworkSettings.Networks}}{{range $v.Aliases}}{{println .}}{{end}}{{end}}' books-backend 2>/dev/null | grep -x 'backend' || true)
    if [ -z "$HAS_BACKEND_ALIAS" ]; then
      docker rm -f books-backend >/dev/null 2>&1 || true
    fi
  fi
  if ! docker ps -a --format '{{.Names}}' | grep -q '^books-backend$'; then
    docker run -d --name books-backend --network "$NETWORK" \
      --network-alias backend \
      --restart unless-stopped \
      -e SPRING_DATASOURCE_URL="jdbc:mysql://books-mysql:3306/books_system?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true" \
      -e SPRING_DATASOURCE_USERNAME=root \
      -e SPRING_DATASOURCE_PASSWORD=12345678 \
      -e SPRING_HTTP_ENCODING_CHARSET=UTF-8 \
      -e SPRING_HTTP_ENCODING_ENABLED=true \
      -e SPRING_HTTP_ENCODING_FORCE=true \
      -e JAVA_TOOL_OPTIONS="-Dfile.encoding=UTF-8 -Xms128m -Xmx512m" \
      -p 8080:8080 "$BACKEND_IMAGE"
  else
    docker start books-backend
  fi
  if ! docker ps -a --format '{{.Names}}' | grep -q '^books-frontend$'; then
    docker run -d --name books-frontend --network "$NETWORK" \
      --restart unless-stopped \
      -p 80:80 "$FRONTEND_IMAGE"
  else
    docker start books-frontend
  fi
}

up() {
  if ! docker image inspect "$BACKEND_IMAGE" >/dev/null 2>&1 || \
     ! docker image inspect "$FRONTEND_IMAGE" >/dev/null 2>&1 || \
     ! docker image inspect "$MYSQL_IMAGE" >/dev/null 2>&1; then
    if [ -f "$TAR_FILE" ]; then
      load_tar
    else
      echo "Missing $TAR_FILE. Place books-system-images.tar in the same directory as run.sh" >&2
      exit 1
    fi
  fi
  start
}

stop() {
  docker rm -f -v books-frontend books-backend books-mysql >/dev/null 2>&1 || true
}

status() {
  docker ps --format 'table {{.Names}}\t{{.Image}}\t{{.Status}}\t{{.Ports}}'
}

logs() {
  docker logs -f "$1"
}

case "$CMD" in
  build)
    build_images
    save_tar
    ;;
  load)
    load_tar
    ;;
  up)
    up
    ;;
  start)
    start
    ;;
  stop)
    stop
    ;;
  status)
    status
    ;;
  logs)
    logs "$2"
    ;;
  *)
    echo "Usage: scripts/run.sh {build|load|start|stop|status|logs <name>}"
    exit 1
    ;;
esac
