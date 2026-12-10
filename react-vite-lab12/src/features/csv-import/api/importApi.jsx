const BASE_URL = "/app/api";

/**
 * Импорт городов через multipart/form-data (загрузка файла)
 * @param {File} file - Файл для импорта (File объект из input[type="file"])
 * @returns {Promise<Object>} - Результат импорта
 */
export async function importCitiesFromJSON(file) {
  // Создаем FormData для multipart/form-data
  const formData = new FormData();
  formData.append('file', file);  // file - это File объект

  // Отправляем файл на бэкенд через multipart/form-data
  // НЕ устанавливаем Content-Type вручную - браузер автоматически установит
  // multipart/form-data с правильным boundary
  const response = await fetch(`${BASE_URL}/imports`, {
    method: "POST",
    // НЕ устанавливаем headers с Content-Type!
    // Браузер автоматически установит: Content-Type: multipart/form-data; boundary=...
    body: formData,  // FormData автоматически обработает multipart
  });

  if (!response.ok) {
    let errorMessage = "Ошибка при импорте файла";
    try {
      const errorData = await response.json();
      if (errorData.errors && Array.isArray(errorData.errors) && errorData.errors.length > 0) {
        // Формируем детальное сообщение об ошибках
        const errorType = errorData.error || "Ошибки";
        errorMessage = `${errorType}:\n${errorData.errors.join("\n")}`;
      } else if (errorData.error) {
        errorMessage = errorData.error;
      }
    } catch {
      const errorText = await response.text();
      if (errorText) {
        errorMessage = errorText;
      }
    }
    throw new Error(errorMessage);
  }

  // Успешный ответ - возвращаем пустой объект или JSON если есть
  try {
    const responseText = await response.text();
    if (responseText) {
      return await response.json();
    }
    return { success: true };
  } catch {
    return { success: true };
  }
}

/**
 * Импорт городов через application/json (старый способ, для обратной совместимости)
 * Использует endpoint /imports/json
 * @param {File} file - Файл для импорта
 * @returns {Promise<Object>} - Результат импорта
 */
export async function importCitiesFromJSONLegacy(file) {
  // Читаем содержимое файла как текст
  const fileContent = await file.text();

  // Отправляем JSON на бэкенд через старый endpoint
  const response = await fetch(`${BASE_URL}/imports/json`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: fileContent,
  });

  if (!response.ok) {
    let errorMessage = "Ошибка при импорте файла";
    try {
      const errorData = await response.json();
      if (errorData.errors && Array.isArray(errorData.errors) && errorData.errors.length > 0) {
        const errorType = errorData.error || "Ошибки";
        errorMessage = `${errorType}:\n${errorData.errors.join("\n")}`;
      } else if (errorData.error) {
        errorMessage = errorData.error;
      }
    } catch {
      const errorText = await response.text();
      if (errorText) {
        errorMessage = errorText;
      }
    }
    throw new Error(errorMessage);
  }

  try {
    return await response.json();
  } catch {
    return { importedCount: 0 };
  }
}

/**
 * Получает историю импорта с пагинацией
 * @param {number} page - Номер страницы (начиная с 1)
 * @param {number} size - Размер страницы
 * @returns {Promise<Object>} - Объект с content, page, size, total
 */
export async function getImportHistory(page = 1, size = 3) {
  const response = await fetch(`${BASE_URL}/imports/history?page=${page}&size=${size}`);

  if (!response.ok) {
    throw new Error("Не удалось получить историю импорта");
  }

  const data = await response.json();
  // Бэкенд возвращает {content, page, size, total}
  return data;
}
