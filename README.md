Guía de arranque del proyecto:
1. Requisitos previos: Ejecutar los siguientes comandos:
    * docker --version
    * docker compose version (Compose v2 o superior)
    * java -version (jAVA 21 O SUPERIOR)
    * export JAVA_HOME=~/.sdkman/candidates/java/21-tem
    * export PATH="$JAVA_HOME/bin:$PATH"
    * mvn -version (versión 3,9 o superior)
    * node -v && npm -v (node 22 o superior)
2. Levantar bases de datos
    * cd Users
    * docker compose -up -d
    * cd ..
    * cd Category
    * docker compose -up -d
    * cd ..
    * cd Bills
    * docker compose -up -d
    * cd ..
3. Compilar los tres servicios
    * cd Users && mvn -DskipTests package && cd ..
    * cd Category && mvn -DskipTests package && cd ..
    * cd Bills && mvn -DskipTests package && cd ..
4. Arrancar los servicios y el frontend. Debe ejecutarse en una terminal cada uno
    * cd Users java -jar target/users-service-1.0.0.jar
    * cd Category java -jar target/category-service-1.0.0.jar
    * cd Bills java -jar target/bills-service-1.0.0.jar
    * cd frontend npm install npm start
5. Abrir la aplicación usando localhost:4200
6. Para usar la aplicación:
    * Regístrate en 'Crear cuenta'
    * Ve a Categorías -> Nueva categoría
    * Ve a Gastos -> Nuevo gasto
    * En Perfil se podrá ver el estado de la cuenta de usuario.
    * En el listado de gastos se podrá ver el resumen de los gastos creados
