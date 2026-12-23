# Thrift Shop (DBMS mini project)

A small website on top of a 5-table MySQL database. Java, JDBC, no framework.

## Run it
1. MySQL: `mysql -u root -p < sql/thrift_mysql.sql`
2. `cp config.properties.example config.properties` and type your MySQL password inside.
3. `mvn compile exec:java`
4. Open http://localhost:8080
