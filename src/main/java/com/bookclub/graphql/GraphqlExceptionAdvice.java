// src/main/java/com/bookclub/graphql/GraphqlExceptionAdvice.java
package com.bookclub.graphql;

import com.bookclub.service.errors.*;
import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.stereotype.Controller;

import javax.security.auth.login.AccountLockedException;
import java.util.Map;

@Controller // acts like @ControllerAdvice for GraphQL controllers
public class GraphqlExceptionAdvice {

    @GraphQlExceptionHandler(InvalidCredentialsException.class)
    public GraphQLError handleInvalidCreds(InvalidCredentialsException ex, DataFetchingEnvironment env) {
        return GraphqlErrorBuilder.newError(env)
                .message(ex.getMessage())
                .extensions(Map.of("code", "INVALID_CREDENTIALS"))
                .build();
    }

    @GraphQlExceptionHandler(AccountNotVerifiedException.class)
    public GraphQLError handleUnverified(AccountNotVerifiedException ex, DataFetchingEnvironment env) {
        System.out.println("GraphqlExceptionAdvice: AccountNotVerifiedException");
        return GraphqlErrorBuilder.newError(env)
                .message(ex.getMessage())
                .extensions(Map.of("code", "ACCOUNT_NOT_VERIFIED"))
                .build();
    }

    @GraphQlExceptionHandler(AccountLockedException.class)
    public GraphQLError handleLocked(AccountLockedException ex, DataFetchingEnvironment env) {
        return GraphqlErrorBuilder.newError(env)
                .message(ex.getMessage())
                .extensions(Map.of("code", "ACCOUNT_LOCKED"))
                .build();
    }

//    @GraphQlExceptionHandler(RateLimitedException.class)
//    public GraphQLError handleRateLimited(RateLimitedException ex, DataFetchingEnvironment env) {
//        return GraphqlErrorBuilder.newError(env)
//                .message(ex.getMessage())
//                .extensions(Map.of("code", "RATE_LIMITED"))
//                .build();
//    }

    // Fallback
    @GraphQlExceptionHandler(Throwable.class)
    public GraphQLError handleGeneric(Throwable ex, DataFetchingEnvironment env) {
        return GraphqlErrorBuilder.newError(env)
                .message("Unexpected error. Please try again.")
                .extensions(Map.of("code", "INTERNAL_ERROR"))
                .build();
    }
}

