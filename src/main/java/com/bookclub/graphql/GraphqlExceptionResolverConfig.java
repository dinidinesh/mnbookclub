package com.bookclub.graphql;

import com.bookclub.service.errors.AccountNotVerifiedException;
import com.bookclub.service.errors.EmailAlreadyRegisteredException;
import com.bookclub.service.errors.InvalidCredentialsException;
import com.bookclub.service.errors.OtpNotVerifiedException;
import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.graphql.execution.DataFetcherExceptionResolver;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;

import java.util.Map;

@Configuration
public class GraphqlExceptionResolverConfig {

    @Bean
    public DataFetcherExceptionResolver graphQlExceptionResolver() {
        return new DataFetcherExceptionResolverAdapter() {
            @Override
            protected GraphQLError resolveToSingleError(Throwable ex, DataFetchingEnvironment env) {

                if (ex instanceof InvalidCredentialsException) {
                    return GraphqlErrorBuilder.newError(env)
                            .message("Invalid email or password.")
                            .extensions(Map.of("code", "INVALID_CREDENTIALS"))
                            .build();
                }

                if (ex instanceof AccountNotVerifiedException) {
                    System.out.println("GraphqlExceptionResolver: AccountNotVerifiedException");
                    return GraphqlErrorBuilder.newError(env)
                            .message("Your account has not been verified yet. \\nPlease check your email for the verification link\\n or contact the administrator.")
                            .extensions(Map.of("code", "ACCOUNT_NOT_VERIFIED"))
                            .build();
                }

                if (ex instanceof OtpNotVerifiedException) {
                    System.out.println("GraphqlExceptionResolver: OtpNotVerifiedException");
                    return GraphqlErrorBuilder.newError(env)
                            .message("Your email is not verified. Please verify your email with OTP and try again.")
                            .extensions(Map.of("code", "PENDING_EMAIL"))
                            .build();
                }

                if (ex instanceof IllegalArgumentException) {
                    return GraphqlErrorBuilder.newError(env)
                            .message(ex.getMessage())
                            .extensions(Map.of("code", "BAD_REQUEST"))
                            .build();
                }

                if (ex instanceof EmailAlreadyRegisteredException) {
                    return GraphqlErrorBuilder.newError(env)
                            .message(ex.getMessage())
                            .extensions(Map.of("code", "EMAIL_ALREADY_REGISTERED"))
                            .build();
                }



                // Fallback: generic message for users; include executionId for server logs only
                return GraphqlErrorBuilder.newError(env)
                        .message("Something went wrong. Please try again.")
                        .extensions(Map.of("code", "INTERNAL_ERROR"))
                        .build();
            }
        };
    }
}
