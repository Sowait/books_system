FROM mysql:8.0
ENV MYSQL_ROOT_PASSWORD=12345678
ENV MYSQL_DATABASE=books_system
COPY database/database.sql /docker-entrypoint-initdb.d/1_database.sql
EXPOSE 3306
