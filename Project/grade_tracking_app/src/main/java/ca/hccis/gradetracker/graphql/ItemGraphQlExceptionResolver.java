package ca.hccis.gradetracker.graphql;

import ca.hccis.gradetracker.exception.ItemValidationException;
import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Surfaces {@link ItemValidationException} as proper {@code BAD_REQUEST}
 * GraphQL errors (with the real business-rule messages) instead of letting
 * Spring GraphQL mask them as a generic internal error.
 *
 * @author TrenholmeC
 * @since 20261204
 */
@Component
public class ItemGraphQlExceptionResolver extends DataFetcherExceptionResolverAdapter {

    @Override
    protected List<GraphQLError> resolveToMultipleErrors(Throwable ex, DataFetchingEnvironment env) {

        if (!(ex instanceof ItemValidationException validationException)) {
            return null;
        }

        return validationException.getErrors().stream()
                .map(message -> GraphqlErrorBuilder.newError(env)
                        .errorType(ErrorType.BAD_REQUEST)
                        .message(message)
                        .build())
                .collect(Collectors.toList());
    }
}
