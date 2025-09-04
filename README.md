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

