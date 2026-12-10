package org.example.exception;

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
      if (current instanceof SQLException) {
        return (SQLException) current;
      }
      current = current.getCause();
    }
    return null;
  }
}
