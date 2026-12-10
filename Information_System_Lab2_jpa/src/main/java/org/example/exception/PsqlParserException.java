package org.example.exception;

import org.eclipse.persistence.exceptions.DatabaseException;

import java.sql.SQLException;

public class PsqlParserException extends RuntimeException {

  public PsqlParserException(RuntimeException cause) {
    super(buildImportErrorMessage(cause), cause);
  }

  private static String buildImportErrorMessage(RuntimeException e) {
    SQLException sqlException = findSqlException(e);

    if (sqlException != null) {
      String state = sqlException.getSQLState();
      if ("40001".equals(state)) {
        return "Ошибка параллельного доступа!";
      }
    }
    String errorMessage = e.getMessage();
    if (errorMessage == null || errorMessage.isEmpty()) {
      errorMessage = "Произошла ошибка!";
    }
    return errorMessage;
  }

  private static SQLException findSqlException(Throwable exception) {
    Throwable current = exception;

    while (current != null) {
      if (current instanceof SQLException sql) {
        return sql;
      }

      if (current instanceof DatabaseException dbEx) {
        Throwable internal = dbEx.getInternalException();

        if (internal instanceof SQLException sql) {
          return sql;
        }
        SQLException nested = findSqlException(internal);
        if (nested != null) return nested;
      }
      current = current.getCause();
    }
    return null;
  }
}
