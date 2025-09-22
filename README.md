# Users API


![alt text](<images/image project.png>)

The Users API is responsible for managing system users, offering CRUD operations and authentication.
It modernizes database access for the legacy system (CLI) by providing a REST API layer that will be used by both the Legacy System and the CIS API.

![alt text](<images/image userApi.png>)

### OBJECTIVE 
- Create a REST API for user operations.
- Implement user CRUD (create, edit, delete, query).
- Ensure authentication/authorization via login and password.
- Integrate with the legacy system while maintaining data consistency.
- Serve as an authentication gateway for the CIS API.


### SCOPE
- User CRUD:
    - Create new user.
    - Edit user.
    - Delete user.
    - Query user

- Authentication:
    - Login with email/password.
    - Session/token generation.

- Legacy Integration:
    - Keep data synchronized with the existing database.
    - Allow the CLI system to continue operating.


### TECHNOLOGIES USED 
- API: RESTful
- Language: Java
- Database: MySQL (RDBMS) -> MongoDB (NoSQL)
- Version Control: Git/GitLab
- Methodology: SCRUM 
- Docker Compose


### How to Establish the Database

- #### Pre-requisites Install docker-compose

  - Unix = ``` sudo apt install docker-compose```

  - Windows = ``` https://docs.docker.com/compose/install/ ```

- #### Running docker-compose
    **Obs:** Follow the command lines strictly, if you are in a Unix System use always **sudo**
    
    1. Go to the directory that have the "docker-compose.yml" file 
    2. Run the docker decoupled : ```docker-compose up -d ``` 
    3. Run the project

- #### Stopping the container

  1. Go to the directory that have the "docker-compose.yml" file
  2. Run the docker decoupled : ```docker-compose down ```
  3. Stop the project
  4. to make sure that the container was down : ```docker ps```

- #### Opening the docker mysql in the terminal: 

  1. Enter the container:
     ```sudo docker exec -it bank_mysql bash```

  2. Connect to the MySQL client (it will ask for the password: 12345678):
     ```mysql -u user_api -p sd3db```

- #### Completely Reset the Database: 

    If you need to delete your local database and start from scratch follow these steps. 
    
    **OBS:** this will erase all data from your local database.

  1. Stop and remove the container
  ```sudo docker-compose down```

  2. Find the volume name
  ``` sudo docker volume ls```

  3. Remove the volume (replace with the correct name)
  ```sudo docker volume rm project-name_mysql_data```

  4. Restart the environment

- #### Important 

  - ##### Credentials:

      - **Ip** : localhost or 127.0.0.1
      - **Docker** mysql port: 3307
      - **Mysql** database name: sd3db
      - **Root** password: sd5
      - **User** name: user_api
      - **User** password: 12345678

  - ##### Main commands:

      - ```docker-compose up -d``` : Run the container 
      - ```docker-compose down``` : 
      - ```docker-compose volumes``` : 
      - ```docker-compose volumes rm "name of the volume"``` :
      - ```docker ps``` : 
      - ```docker exec -it sd3db_container bash``` : 
        - inside the container: ```mysql -u user_api -p sd3db``` : 

- ####  Undestanding how it works:

    - Understanding How It Works To ensure database consistency across all developers, we use Docker Compose. 
      The docker-compose.yml file acts as a blueprint for our environment, automatically setting up the correct MySQL version, credentials, and ports.

    - Furthermore, the init-db/init.sql script runs automatically the first time the database is created.
      It sets up the required tables and populates them with a standard dataset, ensuring everyone on the team starts with the exact same data foundation.

    - Docker saves all your local database changes (newly created users, deletions, etc.) in a persistent volume.
      If you ever want to discard these local changes and reset the database to the clean, initial state defined in init.sql, you can simply delete the Docker volume and restart the environment.
      This workflow avoids tedious manual database management (RDBMS) and provides a quick, standardized way to get a fresh start.
