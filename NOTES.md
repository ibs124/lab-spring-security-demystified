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

```
/SecurityContextHolder
    /SecurityContext
        /Authentication
            /Principal, Credentials, Authorities
```

## Filter 
[Content](#content)

```
Client -- [(Filter0) - (Filter1) - (Filter2) - (Servlet)] 
```

In the servlet architecture, or servlet containers (Tomcat, Jboss, Weblogic) we have
the client initializing a request. The request based on the route is going to hit 
a particular Servlet. Between the client and the servlet that is going to produce the 
response there is a list of ordered filters called "filter chain". 

The filters are used to execute commong logic between requests.
- Side effects, logs
- Pre processing of the request
- Pre processing for security reasons

This concept has nothing to do with Spring, but rather with Servlet architecture.

Client - [Filter0 - (DelegatingFilterProxy(FilterChainProxy)) - Filter2 - Servlet] #A 
                                |
        SecurityFilterChain[ SecurityFilter0, ... SecurityFilterN ] #B

Spring Security has a DelegatingFilterProxy that wraps a SecurityFilterChain. It is
a filter that wraps spring flavoured filter chains of spring filters. Also it acts
as the entry point for spring security. Usually when we use spruing security our 
entire setup is scoped inside the DelegatingFilterProxy (#B). It is worth mentioning
that multiple SecurityFilterChains could be configured and coexist.

In both servlet and spring concepts of filter chains the requests goes through the 
filters and then the response does the same in the opposite direction. In both 
directions filters can be configured to execute logic.

[Chain of responsibility](https://en.wikipedia.org/wiki/Chain-of-responsibility_pattern)

Instead of looping over each filter the filter chain rather follows the chain of
responsibility pattern where each filter either handles or paseses the request untill
the request is served or all filters are discovered.

Spring Security Filters usually behave in the following manner in 3 phases

```java
public void doFilter(
        HttpServletRequest request, HttpServletResponse response, FilterChain chain) {
    // 1. Before the reqyest porceeds further (authentication or rejection)

    // 2. Invoke the rest of the chain
    chain.doFilter(request, response);

    // 3. Once the requst has been fully procesed (cleanup)
    // For example the filter that celans the scurity context after the request is 
    // served so that the identity of the user is protected for the next req
}
```
Filters in the context of Spring Security behave in the same manner. They usually 
protect against exploits by processing the request and making an authenticaiton decision.
The point of the filter is to authenticate or verify the request against given 
requirements in order to protect against the exploit. Almost all filters behave like this:

1. Check weather the filter is responsible for proressing authentication.
2. Make authentication decision and produce a result.
3. Call the filter chain.

The usual goal of the filter as we said is to protect against given exploit. If the 
developer is educated about the exploit and has reasonable strategy for protection then
implementing a filter is encouraged, on the other hand if the exploit is not known the 
effect of filter implementation is not only less benefitial it also adds pefromance and
complexity issues to the project.

## Authentication Provider
[Content](#content)

**Prerequisites** 
In order to dive deep in this subject we must aggree upon some fundamental 
characteristics of the Authentication interface which effectively represents either 

### Authentication 

The **Authentication** object is the product that was produced after some authentication
decision was made by a given **Filter** and can effectively represent one of the 
three states:

- **Authentication request** 
In this state the object consits of a bundle of data or credentials that need to be 
validated in order to produce an authenticated entity. 

- **Successful authentication response**  
In this state the **Authentication** is represented as an object that implements the
interface. In addition the new object could contain additional properties.

- **Failed authentication response** 
In this state the **Authentication** is either **null** or is represented by an object 
that implements the interface however its properties signal that authentiation has failed.

**Example** 
When logging in with a traditional form login with username and password the
**Authentication** first represents a bundle of those credentials, if they are validated
a **UsernamePasswordAuthenticationToken** is created which is an implementation of the
Authentication interface. This new token is then set in the **SecurityContext** and now 
represents authenticated entity. If the credentials are not validated then the 
**Authentication** would be represented as either **null** or other implementation that
represents a non-authenticated entity.

### Authentication Manager

```java
@FunctionalInterface
public interface AuthenticationManager {
	Authentication authenticate(
        Authentication authentication) throws AuthenticationException;
}
```
**Username and password example** 
1. UsernamePasswordAuthenticationToken(Username, Password)
2. AuthenticationManager # authenticate(UsernamePasswordAuthenticationToken)
3. UsernamePasswordAuthenticationToken(UserDetails, Authorities)

As we see in the first step the **Authentication** represents a request with credentials
then the **AuthenticationManager** handles the request and produces an authenticated
entity which is a richer object.

### Provider Manager

As we see **AuthenticationManager** is a very simple interface with a single method 
responsible for processing the authentication request and **ProviderManager** is its 
default and most common implementation. 

When processing the request **ProviderManager** loops over a list of 
**AuthenticationProvider** objects and decides which to call and delegate the request to 
by calling  their **AuthenticationProvider#supports** method. 

```java
public interface AuthenticationProvider {
	@Nullable Authentication authenticate(
        Authentication authentication) throws AuthenticationException;

	boolean supports(Class<?> authentication);
}
```

ProviderManager --> [ AuthenticationProvider0..., AutenticationProviderN ]

The first **AuthenticationProvider** that supports the **Authentication** is called and
it serves the request further.

### ProviderManager.parent

```
/AuthenticationManager # Parent
    /ProviderManager # Child
        /AuthenticationProvider...
```
Usually a **FilterChain** has a **ProviderManager** inside which in turn could have a 
parent **AuthenticationManager**. This hierarchy is possible for example when we have 
multiple **SecurityFilterChain** configured and they have common authentication
mechanisms as well as specialized ones. In that context when an  **Authentication**
request is recieved the **ProviderManager** of the **FilterChain** first checks if his
parent **AuthenticationManager** could be able to serve the request. 
In other words if he **Authentication** is part of the common strategy for authenticating 
then the parent handles it otherwise the **AuthenticationProvider** porceeds.

### Provider Manager Autehntication Events

When **ProviderManager** proceses the authentication request it publishes an **Event**,
through an **EventPublisher**. The **Event** can be listened by an **EventListenr** 
later.

```java
@Configuration
public class Config {
    @Bean
    ApplicationListener<AuthenticationSuccessEvent> successListener() {
        return event -> {...} 
    }
}
```

### Custom Authentication

Usually when we want to perform custom authentication it is encouraged to:
1. Implement custom **Authentication** if the rules are very specific.
2. Implement **AuthenticationProvider** that supports our **Autehntication** or other.
3. Register our **AuthenticationProvider** in the **SecurityFilterChain**.

The **Authentication Decision** which would produce the **Authentication Result** takes 
place in the **AuthenticationProvider** object. Usually there is one **ProviderManager** 
in the **SecurityFilterChain** which deleggates the **Authentication** to the 
first **AuthenticationProvider** that supports that type of **authentication**.

```
HttpServletRequest -> Filter -> Authentication -> ProviderManager -> Authenticaiton
                                                     |
                                                     |
             [ProviderManager0, ProviderManager1, ...ProviderManagerN]
```

The **HttpServletRequest** goes through the **SecurityFilterChain** where each 
**Filter** decides weather to handle or pass it. The **Filter** that decides to handle
the request transforms it into **Authentication** object which at this point represents
an **Authentication Request** and contains the data that needs to be validated.

The filter calls the **ProviderManager** which in turn calls all available 
**AuthenticationProvider** objects. If **AuthenticationProvider** is found that supports
the **Authentiocation** type that provider processes the request, validates the data and
returns a new **Authentication** object from the same type which now represents the 
product of  either successfull or failed authentication. This product is consumed by the 
rest of the components (loggers, event publishers, cachers, other).

When customizing spring security we ususally create a pair of **Authentication** and its
**AuthenticationProvider** and we configure the **AuthenticationProvider** in the 
security filter chain. If our case demands it we might as well implement a **Filter** 
as well which is less desired but still it could be advantageous in some cases. 

```java
@Bean SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) {

    return httpSecurity
            .authenticationProvider(new MyAuthenticationProvider())

            .authorizeHttpRequests(...)

            .httpBasic(Customizer.withDefaults()) 
            .formLogin(Customizer.withDefaults())
            .oauth2Login(Customizer.withDefaults())
            .build();
}
```
The order in which we configure our filters determines which filters have priority. In 
the example above **.httpBasic()** filter is configured above **.formLogin()** meaning 
that if a request comes that could be handleed by both of them, then the 
**.httpBasic()** filter would handle it as it is configured first.

Usually **.authenticationProvider()** calls should be listed above on the top since they
are called by **Filter** objects anyways. Filters must be carefully assmebled since the
order decides which would handle the request in a case of conflict between filters.

## Configurer
[Content](#content)

```java
public interface SecurityBuilder<O> { O build(); }

// Allows for configuring a SecurityBuilder. All SecurityConfigurer first have their init 
// method invoked. After all init methods of all configurers have been invoked, then all
// configurers are invoked with their configure method.
public interface SecurityConfigurer<O, B extends SecurityBuilder<O>> {

// Initialize the SecurityBuilder. Here only shared state should be created and modified, 
// but not properties on the SecurityBuilder used for building the object. This ensures 
// that the configure method uses the correct shared objects when building. 
// Configurers should be applied here.
	void init(B builder);

// Configure the SecurityBuilder by setting the necessary properties on it.
	void configure(B builder);
}
```
Configurers are components that we use in order to configure our custom **Filter**, 
**AutenticationProvider** or any other custom logic inside a single bean and then simply
apply those configurations and objects to the **SecurityFilterChain**.

```java
public class RobotConfigurer extends
        AbstractHttpConfigurer<RobotConfigurer, HttpSecurity> {

    @Override
    public void init(HttpSecurity http) {
        http.authenticationProvider(new RobotAuthenticationProvider());
    }

    @Override
    public void configure(HttpSecurity http) {
        AuthenticationManager authManager = http
                .getSharedObject(AuthenticationManager.class);

        RobotFilterV2 robotFilterV2 = new RobotFilterV2(authManager);

        http.addFilterBefore(
                robotFilterV2, UsernamePasswordAuthenticationFilter.class);
    }
}

@Bean SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) {
    return httpSecurity
            // Authentication providers, authorization filter, other filters...
            .with(new RobotLoginConfigurer())
            .build();
}
```

## Spring Boot Auto Configuration
[Content](#content)
