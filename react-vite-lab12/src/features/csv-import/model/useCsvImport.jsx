import { useState } from "react";
import { importCitiesFromJSON } from "../api/importApi";

export function useJsonImport({ onClose, reloadCities }) {
  const [file, setFile] = useState(null);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const handleFileChange = (event) => {
    const selectedFile = event.target.files[0];
    if (selectedFile) {
      if (
        selectedFile.type === "application/json" ||
        selectedFile.name.endsWith(".json")
      ) {
        setFile(selectedFile);
        setError("");
        setSuccess("");
      } else {
        setError("Пожалуйста, выберите JSON файл");
        setFile(null);
      }
    }
  };

  const handleImport = async () => {
    if (!file) {
      setError("Пожалуйста, выберите файл для импорта");
      return;
    }

    setIsLoading(true);
    setError("");
    setSuccess("");

    try {
      const result = await importCitiesFromJSON(file);
      setSuccess(`Импорт успешно запущен!"}`);

      // Обновляем список городов после успешного импорта
      if (reloadCities) {
        setTimeout(() => {
          reloadCities();
        }, 1000);
      }

      // Закрываем модальное окно через 2 секунды
      setTimeout(() => {
        onClose();
        setFile(null);
        setSuccess("");
      }, 2000);
    } catch (err) {
      setError(err.message || "Ошибка при импорте файла");
    } finally {
      setIsLoading(false);
    }
  };

  const handleClose = () => {
    setFile(null);
    setError("");
    setSuccess("");
    onClose();
  };

  return {
    file,
    isLoading,
    error,
    success,
    handleFileChange,
    handleImport,
    handleClose,
  };
}
