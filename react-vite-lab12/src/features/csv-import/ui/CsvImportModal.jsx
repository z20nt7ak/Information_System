import "./CsvImportModal.css";
import Button from "../../../shared/ui/Button/Button";
import { useJsonImport } from "../model/useCsvImport";

function JsonImportModal({ isOpen, onClose, reloadCities }) {
  const {
    file,
    isLoading,
    error,
    success,
    handleFileChange,
    handleImport,
    handleClose,
  } = useJsonImport({ onClose, reloadCities });

  if (!isOpen) return null;

  return (
    <div className="modal-overlay">
      <div className="modal-content json-import-modal">
        <h2>Импорт городов из JSON файла</h2>
        
        <div className="json-import-info">
          <p>
            <strong>Формат JSON файла (массив объектов):</strong>
          </p>
          <p className="json-import-note">
            <strong>Обязательные поля:</strong> name, area, population, capital, coordinates (x, y)<br/>
            <strong>Опциональные поля:</strong> establishmentDate (формат: YYYY-MM-DD), metersAboveSeaLevel (целое число), 
            timezone (целое число, от -12 до 15), agglomeration (число), climate (OCEANIC/STEPPE/TUNDRA), governor (height - число &gt; 0)<br/>
            <strong>Ограничения:</strong> area &gt; 0, population &gt; 0 (целое), coordinates.x &gt; -474, coordinates.y &gt; -84
          </p>
        </div>

        <div className="json-import-file-input">
          <input
            type="file"
            accept=".json,application/json"
            onChange={handleFileChange}
            disabled={isLoading}
            id="json-file-input"
          />
          {file && (
            <div className="json-import-file-name">
              Выбранный файл: <strong>{file.name}</strong>
            </div>
          )}
        </div>

        {error && (
          <div className="json-import-error">
            {error.split("\n").map((line, index) => (
              <div key={index}>{line}</div>
            ))}
          </div>
        )}

        {success && (
          <div className="json-import-success">{success}</div>
        )}

        <div className="json-import-buttons">
          <Button onClick={handleClose} disabled={isLoading}>
            Отмена
          </Button>
          <Button 
            onClick={handleImport} 
            disabled={!file || isLoading}
            style={{ 
              backgroundColor: isLoading ? "#ccc" : "#4CAF50",
              color: "white"
            }}
          >
            {isLoading ? "Импорт..." : "Импортировать"}
          </Button>
        </div>
      </div>
    </div>
  );
}

export default JsonImportModal;
