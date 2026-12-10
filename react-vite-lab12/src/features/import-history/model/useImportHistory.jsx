import { useState, useCallback } from "react";
import { getImportHistory } from "../../csv-import/api/importApi";

export function useImportHistory() {
  const [history, setHistory] = useState([]);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState("");
  const [total, setTotal] = useState(0);
  const [currentPage, setCurrentPage] = useState(1);
  const pageSize = 3;

  const loadHistory = useCallback(async (page = 1, size = pageSize) => {
    setIsLoading(true);
    setError("");

    try {
      const data = await getImportHistory(page, size);
      setHistory(Array.isArray(data.content) ? data.content : []);
      setTotal(data.total || 0);
      setCurrentPage(data.page || page);
    } catch (err) {
      setError(err.message || "Ошибка при загрузке истории");
      setHistory([]);
      setTotal(0);
    } finally {
      setIsLoading(false);
    }
  }, []);

  const loadPage = useCallback((page) => {
    loadHistory(page, pageSize);
  }, [loadHistory]);

  return {
    history,
    isLoading,
    error,
    total,
    currentPage,
    totalPages: Math.ceil(total / pageSize) || 1,
    loadHistory,
    loadPage,
  };
}
