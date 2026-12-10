const BASE_URL = "/app/api";

/**
 * Импорт городов через multipart/form-data (загрузка файла)
 * @param {File} file - Файл для импорта (File объект из input[type="file"])
 * @returns {Promise<Object>} - Результат импорта
 */
export async function importCitiesFromJSON(file) {
  const formData = new FormData();
  formData.append('file', file);

  const response = await fetch(`${BASE_URL}/imports`, {
    method: "POST",
    body: formData,
  });

  // Получаем Content-Type для определения формата ответа
  const contentType = response.headers.get("content-type") || "";

  if (!response.ok) {
    let errorMessage = "Ошибка при импорте файла";

    try {
      if (contentType.includes("application/json")) {
        // JSON формат (исключение в catch блоке)
        const errorData = await response.json();
        errorMessage = errorData.error || errorMessage;
      } else {
        // TEXT_PLAIN формат (ошибки валидации)
        const errorText = await response.text();
        if (errorText) {
          errorMessage = errorText;
        }
      }
    } catch (e) {
      // Если не удалось прочитать, пробуем text
      try {
        const errorText = await response.text();
        if (errorText) {
          errorMessage = errorText;
        }
      } catch (e2) {
        console.error("Ошибка при чтении ответа:", e2);
      }
    }

    throw new Error(errorMessage);
  }

  // Успешный ответ (200 OK)
  // Проверяем, есть ли тело ответа
  if (contentType.includes("application/json")) {
    try {
      // Клонируем response, чтобы можно было прочитать несколько раз
      const clonedResponse = response.clone();
      const text = await clonedResponse.text();
      if (text && text.trim()) {
        return await response.json();
      }
    } catch (e) {
      // Если не JSON или пустое тело - возвращаем успех
    }
  }

  // Пустое тело или не JSON - возвращаем успех
  return { success: true };
}

/**
 * Импорт городов через application/json (старый способ)
 */
export async function importCitiesFromJSONLegacy(file) {
  const fileContent = await file.text();

  const response = await fetch(`${BASE_URL}/imports/json`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: fileContent,
  });

  const contentType = response.headers.get("content-type") || "";

  if (!response.ok) {
    let errorMessage = "Ошибка при импорте файла";

    try {
      if (contentType.includes("application/json")) {
        const errorData = await response.json();
        if (errorData.errors && Array.isArray(errorData.errors) && errorData.errors.length > 0) {
          const errorType = errorData.error || "Ошибки";
          errorMessage = `${errorType}:\n${errorData.errors.join("\n")}`;
        } else if (errorData.error) {
          errorMessage = errorData.error;
        }
      } else {
        const errorText = await response.text();
        if (errorText) {
          errorMessage = errorText;
        }
      }
    } catch (e) {
      try {
        const errorText = await response.text();
        if (errorText) {
          errorMessage = errorText;
        }
      } catch (e2) {
        console.error("Ошибка при чтении ответа:", e2);
      }
    }

    throw new Error(errorMessage);
  }

  try {
    const text = await response.text();
    if (text && text.trim()) {
      // Парсим только если есть содержимое
      return JSON.parse(text);
    }
    return { importedCount: 0 };
  } catch {
    return { importedCount: 0 };
  }
}

/**
 * Получает историю импорта с пагинацией
 */
export async function getImportHistory(page = 1, size = 3) {
  const response = await fetch(`${BASE_URL}/imports/history?page=${page}&size=${size}`);

  if (!response.ok) {
    throw new Error("Не удалось получить историю импорта");
  }

  return await response.json();
}