## wget -c http://archive.apache.org/dist/tomcat/tomcat-9/v9.0.89/bin/apache-tomcat-9.0.89.tar.gz
## tar -zxvf apache-tomcat-9.0.89.tar.gz
## mv apache-tomcat-9.0.89 tomcat
## rmdir --ignore-fail-on-non-empty ./ROOT
## git merge --no-ff

## docker pull mariadb
## docker run --name mysql-container -e MYSQL_ROOT_PASSWORD=123456 -d -p 3306:3306 mariadb:latest
## docker exec -it mysql-container bash
## docker ps -a
## docker cp ./db.sql e3a975b02a63:/root
## 

