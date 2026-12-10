import { useState, useEffect, useRef } from "react";
import "./ManageEntitiesModal.css";
import "../../../shared/ui/Table/Table.css";
import InputNumbers from "../../../shared/ui/Input/InputNumbers";
import {
  getCoordinatesListPagination,
  updateCoordinates,
  deleteCoordinates,
} from "../../modal-add-city/api/coordinatesApi";
import {
  getHumansListPagination,
  updateHuman,
  deleteHuman,
} from "../../modal-add-city/api/humansApi";
import { useWebSocket } from "../../../shared/hooks/useWebSocket";

function ManageEntitiesModal({ isOpen, onClose }) {
  const [coordinates, setCoordinates] = useState([]);
  const [humans, setHumans] = useState([]);
  const [editingCoord, setEditingCoord] = useState(null);
  const [editingHuman, setEditingHuman] = useState(null);
  const [coordForm, setCoordForm] = useState({ x: "", y: "" });
  const [humanForm, setHumanForm] = useState({ passportId: "", height: "" });
  const [error, setError] = useState("");
  const [coordCurrentPage, setCoordCurrentPage] = useState(1);
  const [coordTotalPages, setCoordTotalPages] = useState(1);
  const [humanCurrentPage, setHumanCurrentPage] = useState(1);
  const [humanTotalPages, setHumanTotalPages] = useState(1);
  const pageSize = 3;

  // Используем ref для хранения актуальных значений страниц для интервала
  const coordCurrentPageRef = useRef(coordCurrentPage);
  const humanCurrentPageRef = useRef(humanCurrentPage);

  // Обновляем ref при изменении страниц
  useEffect(() => {
    coordCurrentPageRef.current = coordCurrentPage;
  }, [coordCurrentPage]);

  useEffect(() => {
    humanCurrentPageRef.current = humanCurrentPage;
  }, [humanCurrentPage]);

  useEffect(() => {
    if (isOpen) {
      loadCoordinates();
      loadHumans();
    }
  }, [isOpen, coordCurrentPage, humanCurrentPage]);

  // Подключение к WebSocket для получения уведомлений об обновлениях
  useWebSocket('/app/webSocket', (message) => {
    if (!isOpen) return;

    // При получении сообщения от сервера обновляем данные
    if (message.type === 'coordinates_updated' || message.type === 'coordinates_deleted' || message.type === 'coordinates_created') {
      loadCoordinates(coordCurrentPageRef.current);
    }
    if (message.type === 'humans_updated' || message.type === 'humans_deleted' || message.type === 'humans_created') {
      loadHumans(humanCurrentPageRef.current);
    }
  }, isOpen);

  const loadCoordinates = async (page = null) => {
    try {
      const currentPage = page !== null ? page : coordCurrentPage;
      const data = await getCoordinatesListPagination(currentPage, pageSize);
      let contentArray = [];
      let total = 0;

      if (data.content) {
        contentArray = Array.isArray(data.content) ? data.content : [];
        total = data.total || contentArray.length;
      } else {
        // Fallback для старого формата без пагинации
        contentArray = Array.isArray(data) ? data : [];
        total = contentArray.length;
      }

      // Если API вернул больше элементов, чем pageSize, или нет пагинации, применяем её на фронтенде
      const totalPages = Math.max(1, Math.ceil(total / pageSize));
      let paginatedContent;
      let finalPage = currentPage;

      if (contentArray.length > pageSize || !data.content) {
        // Применяем пагинацию на фронтенде
        const startIndex = (currentPage - 1) * pageSize;
        const endIndex = startIndex + pageSize;
        paginatedContent = contentArray.slice(startIndex, endIndex);

        // Если текущая страница пустая и не первая, переходим на предыдущую
        if (paginatedContent.length === 0 && currentPage > 1 && total > 0) {
          finalPage = currentPage - 1;
          const newStartIndex = (finalPage - 1) * pageSize;
          const newEndIndex = newStartIndex + pageSize;
          paginatedContent = contentArray.slice(newStartIndex, newEndIndex);
        }
      } else {
        // API правильно применяет пагинацию - используем данные как есть
        paginatedContent = contentArray;

        // Если страница пустая и не первая, и это не из-за того что мы запросили несуществующую страницу
        if (paginatedContent.length === 0 && currentPage > 1 && total > 0) {
          finalPage = currentPage - 1;
          const prevData = await getCoordinatesListPagination(
              finalPage,
              pageSize,
          );
          const prevContentArray = prevData.content
              ? Array.isArray(prevData.content)
                  ? prevData.content
                  : []
              : Array.isArray(prevData)
                  ? prevData
                  : [];
          paginatedContent = prevContentArray;
        }
      }

      setCoordinates(paginatedContent);
      setCoordTotalPages(totalPages);

      // Обновляем страницу, если она изменилась
      if (finalPage !== currentPage) {
        setCoordCurrentPage(finalPage);
      } else if (currentPage > totalPages && totalPages > 0) {
        // Если текущая страница больше общего количества страниц, переходим на последнюю
        setCoordCurrentPage(totalPages);
      }
    } catch (e) {
      setError("Ошибка при загрузке координат: " + e.message);
    }
  };

  const loadHumans = async (page = null) => {
    try {
      const currentPage = page !== null ? page : humanCurrentPage;
      const data = await getHumansListPagination(currentPage, pageSize);
      let contentArray = [];
      let total = 0;

      if (data.content) {
        contentArray = Array.isArray(data.content) ? data.content : [];
        total = data.total || contentArray.length;
      } else {
        // Fallback для старого формата без пагинации
        contentArray = Array.isArray(data) ? data : [];
        total = contentArray.length;
      }

      // Если API вернул больше элементов, чем pageSize, или нет пагинации, применяем её на фронтенде
      const totalPages = Math.max(1, Math.ceil(total / pageSize));
      let paginatedContent;
      let finalPage = currentPage;

      if (contentArray.length > pageSize || !data.content) {
        // Применяем пагинацию на фронтенде
        const startIndex = (currentPage - 1) * pageSize;
        const endIndex = startIndex + pageSize;
        paginatedContent = contentArray.slice(startIndex, endIndex);

        // Если текущая страница пустая и не первая, переходим на предыдущую
        if (paginatedContent.length === 0 && currentPage > 1 && total > 0) {
          finalPage = currentPage - 1;
          const newStartIndex = (finalPage - 1) * pageSize;
          const newEndIndex = newStartIndex + pageSize;
          paginatedContent = contentArray.slice(newStartIndex, newEndIndex);
        }
      } else {
        // API правильно применяет пагинацию - используем данные как есть
        paginatedContent = contentArray;

        // Если страница пустая и не первая, и это не из-за того что мы запросили несуществующую страницу
        if (paginatedContent.length === 0 && currentPage > 1 && total > 0) {
          finalPage = currentPage - 1;
          const prevData = await getHumansListPagination(finalPage, pageSize);
          const prevContentArray = prevData.content
              ? Array.isArray(prevData.content)
                  ? prevData.content
                  : []
              : Array.isArray(prevData)
                  ? prevData
                  : [];
          paginatedContent = prevContentArray;
        }
      }

      setHumans(paginatedContent);
      setHumanTotalPages(totalPages);

      // Обновляем страницу, если она изменилась
      if (finalPage !== currentPage) {
        setHumanCurrentPage(finalPage);
      } else if (currentPage > totalPages && totalPages > 0) {
        // Если текущая страница больше общего количества страниц, переходим на последнюю
        setHumanCurrentPage(totalPages);
      }
    } catch (e) {
      setError("Ошибка при загрузке губернаторов: " + e.message);
    }
  };

  const handleCoordEdit = (coord) => {
    setEditingCoord(coord.id);
    setCoordForm({ x: String(coord.x), y: String(coord.y) });
  };

  const handleCoordSave = async (id) => {
    const xValue = parseFloat(coordForm.x);
    const yValue = parseFloat(coordForm.y);

    if (isNaN(xValue) || xValue <= -474) {
      setError("X должно быть числом, больше -474");
      return;
    }

    if (isNaN(yValue) || yValue <= -84) {
      setError("Y должно быть числом, больше -84");
      return;
    }

    try {
      await updateCoordinates(id, { x: xValue, y: yValue });
      setEditingCoord(null);
      setCoordForm({ x: "", y: "" });
      setError("");
      // Используем актуальную страницу - загружаем данные для текущей страницы
      await loadCoordinates(coordCurrentPage);
    } catch (e) {
      setError("Ошибка при обновлении координат: " + e.message);
    }
  };

  const handleCoordCancel = () => {
    setEditingCoord(null);
    setCoordForm({ x: "", y: "" });
    setError("");
  };

  const handleCoordDelete = async (id) => {
    try {
      await deleteCoordinates(id);
      setError("");
      // Используем актуальную страницу - загружаем данные для текущей страницы
      await loadCoordinates(coordCurrentPage);
    } catch (e) {
      setError("Ошибка при удалении координат: " + e.message);
    }
  };

  const handleHumanEdit = (human) => {
    setEditingHuman(human.id);
    setHumanForm({
      passportId: String(human.passportId || ""),
      height: String(human.height),
    });
  };

  const handleHumanSave = async (oldId) => {
    const passportIdValue = parseInt(humanForm.passportId);
    const heightValue = parseFloat(humanForm.height);

    if (
        isNaN(passportIdValue) ||
        passportIdValue <= 0 ||
        !Number.isInteger(passportIdValue)
    ) {
      setError("Passport ID должно быть целым положительным числом");
      return;
    }

    if (isNaN(heightValue) || heightValue <= 0) {
      setError("Height должно быть числом, больше 0");
      return;
    }

    try {
      await updateHuman(oldId, {
        passportId: passportIdValue,
        height: heightValue,
      });
      setEditingHuman(null);
      setHumanForm({ passportId: "", height: "" });
      setError("");
      // Используем актуальную страницу - загружаем данные для текущей страницы
      await loadHumans(humanCurrentPage);
    } catch (e) {
      setError("Ошибка при обновлении губернатора: " + e.message);
    }
  };

  const handleHumanCancel = () => {
    setEditingHuman(null);
    setHumanForm({ passportId: "", height: "" });
    setError("");
  };

  const handleHumanDelete = async (id) => {
    try {
      await deleteHuman(id);
      setError("");
      // Используем актуальную страницу - загружаем данные для текущей страницы
      await loadHumans(humanCurrentPage);
    } catch (e) {
      setError("Ошибка при удалении губернатора: " + e.message);
    }
  };

  if (!isOpen) return null;

  return (
      <div className="modal-overlay">
        <div className="modal-content manage-entities-modal">
          <div className="modal-header">
            <h2>Управление координатами и губернаторами</h2>
            <button
                className="delete-btn"
                onClick={onClose}
                style={{ marginLeft: "10px" }}
            >
              Закрыть
            </button>
          </div>

          {error && (
              <div
                  className="error-message"
                  style={{ color: "red", margin: "10px 0" }}
              >
                {error}
                <button className="close-btn" onClick={() => setError("")}>
                  ×
                </button>
              </div>
          )}

          <div className="entities-container">
            <div className="entities-section">
              <h3>Координаты</h3>
              <table className="entities-table">
                <thead>
                <tr>
                  <th>ID</th>
                  <th>X</th>
                  <th>Y</th>
                  <th>Действия</th>
                </tr>
                </thead>
                <tbody>
                {coordinates.map((coord) => (
                    <tr key={coord.id}>
                      {editingCoord === coord.id ? (
                          <>
                            <td>{coord.id}</td>
                            <td>
                              <InputNumbers
                                  name="x"
                                  value={coordForm.x}
                                  onChange={(e) => {
                                    setCoordForm({ ...coordForm, x: e.target.value });
                                  }}
                                  placeholder="X"
                              />
                            </td>
                            <td>
                              <InputNumbers
                                  name="y"
                                  value={coordForm.y}
                                  onChange={(e) => {
                                    setCoordForm({ ...coordForm, y: e.target.value });
                                  }}
                                  placeholder="Y"
                              />
                            </td>
                            <td>
                              <button
                                  className="delete-btn"
                                  onClick={() => handleCoordSave(coord.id)}
                                  style={{ marginRight: "5px" }}
                              >
                                Сохранить
                              </button>
                              <button
                                  className="delete-btn"
                                  onClick={handleCoordCancel}
                              >
                                Отмена
                              </button>
                            </td>
                          </>
                      ) : (
                          <>
                            <td>{coord.id}</td>
                            <td>{coord.x}</td>
                            <td>{coord.y}</td>
                            <td>
                              <button
                                  className="delete-btn"
                                  onClick={() => handleCoordEdit(coord)}
                                  style={{ marginRight: "5px" }}
                              >
                                Обновить
                              </button>
                              <button
                                  className="delete-btn"
                                  onClick={() => handleCoordDelete(coord.id)}
                              >
                                Удалить
                              </button>
                            </td>
                          </>
                      )}
                    </tr>
                ))}
                </tbody>
                <tfoot>
                <tr>
                  <td colSpan={4} style={{ textAlign: "center" }}>
                    {coordCurrentPage > 1 && (
                        <button
                            className="pagination-btn"
                            onClick={() =>
                                setCoordCurrentPage(coordCurrentPage - 1)
                            }
                        >
                          Назад
                        </button>
                    )}
                    <span style={{ margin: "0 12px" }}>
                      Страница {coordCurrentPage} из {coordTotalPages}
                    </span>
                    {coordCurrentPage < coordTotalPages && (
                        <button
                            className="pagination-btn"
                            onClick={() =>
                                setCoordCurrentPage(coordCurrentPage + 1)
                            }
                        >
                          Вперед
                        </button>
                    )}
                  </td>
                </tr>
                </tfoot>
              </table>
            </div>

            <div className="entities-section">
              <h3>Губернаторы</h3>
              <table className="entities-table">
                <thead>
                <tr>
                  <th>ID</th>
                  <th>Passport ID</th>
                  <th>Height</th>
                  <th>Действия</th>
                </tr>
                </thead>
                <tbody>
                {humans.map((human) => (
                    <tr key={human.id}>
                      {editingHuman === human.id ? (
                          <>
                            <td>{human.id}</td>
                            <td>
                              <InputNumbers
                                  name="passportId"
                                  value={humanForm.passportId}
                                  onChange={(e) => {
                                    setHumanForm({
                                      ...humanForm,
                                      passportId: e.target.value,
                                    });
                                  }}
                                  placeholder="Passport ID"
                              />
                            </td>
                            <td>
                              <InputNumbers
                                  name="height"
                                  value={humanForm.height}
                                  onChange={(e) => {
                                    setHumanForm({
                                      ...humanForm,
                                      height: e.target.value,
                                    });
                                  }}
                                  placeholder="Height"
                              />
                            </td>
                            <td>
                              <button
                                  className="delete-btn"
                                  onClick={() => handleHumanSave(human.id)}
                                  style={{ marginRight: "5px" }}
                              >
                                Сохранить
                              </button>
                              <button
                                  className="delete-btn"
                                  onClick={handleHumanCancel}
                              >
                                Отмена
                              </button>
                            </td>
                          </>
                      ) : (
                          <>
                            <td>{human.id}</td>
                            <td>{human.passportId ?? ""}</td>
                            <td>{human.height}</td>
                            <td>
                              <button
                                  className="delete-btn"
                                  onClick={() => handleHumanEdit(human)}
                                  style={{ marginRight: "5px" }}
                              >
                                Обновить
                              </button>
                              <button
                                  className="delete-btn"
                                  onClick={() => handleHumanDelete(human.id)}
                              >
                                Удалить
                              </button>
                            </td>
                          </>
                      )}
                    </tr>
                ))}
                </tbody>
                <tfoot>
                <tr>
                  <td colSpan={4} style={{ textAlign: "center" }}>
                    {humanCurrentPage > 1 && (
                        <button
                            className="pagination-btn"
                            onClick={() =>
                                setHumanCurrentPage(humanCurrentPage - 1)
                            }
                        >
                          Назад
                        </button>
                    )}
                    <span style={{ margin: "0 12px" }}>
                      Страница {humanCurrentPage} из {humanTotalPages}
                    </span>
                    {humanCurrentPage < humanTotalPages && (
                        <button
                            className="pagination-btn"
                            onClick={() =>
                                setHumanCurrentPage(humanCurrentPage + 1)
                            }
                        >
                          Вперед
                        </button>
                    )}
                  </td>
                </tr>
                </tfoot>
              </table>
            </div>
          </div>
        </div>
      </div>
  );
}

export default ManageEntitiesModal;
