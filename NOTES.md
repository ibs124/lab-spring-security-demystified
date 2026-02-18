# Spring Security Demystified Notebook

## Content
- [Demo](#demo)
- [Authentication](#authentication)
- [Filter](#filter)
- [Authentication Provider](#authentication-provider)
- [Configurer](#configurer)
- [Spring Boot Auto-Configuration](#spring-boot-auto-configuration)

## Demo

**OAUTH2 SETUP**
- Obtain oauth2 credentials (client_id, client_secret) from google
- Configure the credentials in application .properties or .yml
- Add "spring-boot-starter-security-oauth2-client"
- Enable the Spring Security DSL by calling #oauth2Login(args...)

## Authentication  
[Content](#content)

This is the core concept of Spring Security. Authentication is what Spring Security
produces which is later consumed by our api. It is then used for:
- Authenticaiton (authn): Who is the user?
- Authorization (authz): What the user is allowed to perform (x, y, z)

The Authentication object represents a logged in user and contains:
- Principal: User identity (name, email...)
- GrantedAuthorities: Permissions of the user
- .isAuthenticated(): Almost always true otherwise the request would be blocked
- details about the request: IP, etc..
- Credentials: Password, which is often null

For the purpose of flexibility the principal is defined as "Object" thus providing
enormous opportunities since it could be anything. As a consequence we must be very
careful with what concrete type are we working with.

Also Authentication extends Principal but it also has a method getPrincipal(), in 
fact those two Principal classes are different.
- Authentication extends: java.security.Principal 
- Authentication#getPrincipal returns: Object

By default form logins produce UsernamePasswordAuthenticationToken (UPAT) which is an
implementation of Authentication, it is recommended to create custom implementations
if our auth behaves differently rather than overload UPAT.

After successfull authentication spring security stores the object in a 
SecurityContext which itself is wrapped inside SecurityContextHolder.

Authentication auth = SecurityContextHolder.getContext().getAuthentication();

We can access the auth object through the SecurityContextHolder or by injecting It
as method arg in a spring managed bean (usually this is recommended).

!!! It is often advised against the useage of global static objects. In the case of 
SecurityContextHolder it is safe because it is defined as thread local variable. 
Never the less using dependency injection is always the safest choise and encouraged.

/SecurityContextHolder
    /SecurityContext
        /Authentication
            /Principal, Credentials, Authorities

## Filter 
[Content](#content)


## Authentication Provider
[Content](#content)

## Configurer
[Content](#content)

## Spring Boot Auto Configuration
[Content](#content)
