import "./ImportHistory.css";
import { useEffect } from "react";
import Button from "../../../shared/ui/Button/Button";
import { useImportHistory } from "../model/useImportHistory";

function ImportHistory({ isOpen, onClose }) {
  const {
    history,
    isLoading,
    error,
    loadHistory,
    loadPage,
    currentPage,
    totalPages,
  } = useImportHistory();

  // Загружаем историю при открытии модального окна
  useEffect(() => {
    if (isOpen) {
      loadHistory();
    }
  }, [isOpen, loadHistory]);

  if (!isOpen) return null;

  const getStatusText = (status) => {
    const statusMap = {
      SUCCESS: "Успешно",
      SUCCSESS: "Успешно",
      FAILED: "Ошибка",
      IN_PROGRESS: "В процессе",
      PENDING: "Ожидание",
    };
    return statusMap[status] || status;
  };

  const getStatusClass = (status) => {
    const classMap = {
      SUCCESS: "status-success",
      SUCCSESS: "status-success",
      FAILED: "status-failed",
      IN_PROGRESS: "status-in-progress",
      PENDING: "status-pending",
    };
    return classMap[status] || "";
  };

  return (
    <div className="modal-overlay">
      <div className="modal-content import-history-modal">
        <h2>История импорта</h2>

        {error && <div className="import-history-error">{error}</div>}

        {isLoading ? (
          <div className="import-history-loading">Загрузка...</div>
        ) : (
          <table className="import-history-table">
            <thead>
              <tr>
                <th className="id-column-header">ID операции</th>
                <th>Статус</th>
                <th>Добавлено объектов</th>
              </tr>
            </thead>
            <tbody>
              {history.map((item) => {
                const status =
                  item.importStatus?.importStatus ||
                  item.importStatus ||
                  item.status;
                const importedCount =
                  item.importedCount ||
                  item.imported_count ||
                  item.count ||
                  0;

                return (
                  <tr
                    key={item.id || item.operationId || item.operation_id}
                  >
                    <td className="id-column">
                      {item.id ||
                        item.operationId ||
                        item.operation_id ||
                        "N/A"}
                    </td>
                    <td>
                      <span
                        className={`status-badge ${getStatusClass(status)}`}
                      >
                        {getStatusText(status)}
                      </span>
                    </td>
                    <td>{importedCount}</td>
                  </tr>
                );
              })}
            </tbody>
            <tfoot>
              <tr>
                <td colSpan={3} style={{ textAlign: "center" }}>
                  {currentPage > 1 && (
                    <button
                      className="pagination-btn"
                      onClick={() => loadPage(currentPage - 1)}
                    >
                      Назад
                    </button>
                  )}
                  <span style={{ margin: "0 12px" }}>
                    Страница {currentPage} из {totalPages || 1}
                  </span>
                  {currentPage < totalPages && (
                    <button
                      className="pagination-btn"
                      onClick={() => loadPage(currentPage + 1)}
                    >
                      Вперед
                    </button>
                  )}
                </td>
              </tr>
            </tfoot>
          </table>
        )}

        <div className="import-history-buttons">
          <Button onClick={onClose}>Закрыть</Button>
        </div>
      </div>
    </div>
  );
}

export default ImportHistory;
