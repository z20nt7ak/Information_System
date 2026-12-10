import { useState, useEffect, useCallback, useRef } from "react";
import "./styles/App.css";
import Button from "../shared/ui/Button/Button.jsx";
import Header from "../shared/ui/Header/Header.jsx";
import Table from "../shared/ui/Table/Table.jsx";
import Modal from "../features/modal-add-city/ui/Modal.jsx";
import ModalUpdate from "../features/modal-update-city/ui/ModalUpdate.jsx";
import MinPopulationCities from "../features/min-population-cities/ui/MinPopulationCities.jsx";
import OtherFunctions from "../features/otherFunctions/ui/otherFunctions.jsx";
import CitiesWithTimezone from "../features/cities-with-timezone/ui/CitiesWithTimezone.jsx";
import JsonImportModal from "../features/csv-import/ui/CsvImportModal.jsx";
import ImportHistory from "../features/import-history/ui/ImportHistory.jsx";
import ManageEntitiesModal from "../features/manage-entities/ui/ManageEntitiesModal.jsx";
import { useWebSocket } from "../shared/hooks/useWebSocket";

function App() {
  const [errorMsg, setErrorMsg] = useState("");
  const [isOpen, setIsOpen] = useState(false);
  const [cities, setCities] = useState([]);
  const [updateModalOpen, setUpdateModalOpen] = useState(false);
  const [cityToEdit, setCityToEdit] = useState(null);
  const [currentPage, setCurrentPage] = useState(1);
  const [totalPages, setTotalPages] = useState(1);
  const [view, setView] = useState("table");
  const [jsonImportOpen, setJsonImportOpen] = useState(false);
  const [importHistoryOpen, setImportHistoryOpen] = useState(false);
  const [manageEntitiesOpen, setManageEntitiesOpen] = useState(false);
  const pageSize = 3;
  const currentPageRef = useRef(currentPage);

  useEffect(() => {
    currentPageRef.current = currentPage;
  }, [currentPage]);

  const reloadCities = useCallback(() => {
    fetch(`/app/api/cities?page=${currentPageRef.current}&size=${pageSize}`)
        .then((response) => response.json())
        .then((data) => {
          setCities(Array.isArray(data.content) ? data.content : []);
          setTotalPages(Math.ceil(data.total / pageSize));
        })
        .catch(() => setCities([]));
  }, [pageSize]);

  const handleDelete = (id) => {
    fetch(`/app/api/cities/${id}`, {
      method: "DELETE",
    }).then(async (res) => {
      if (res.ok) {
        reloadCities();
        setErrorMsg("");
      } else if (res.status === 409) {
        const errorText = await res.text();
        setErrorMsg(errorText);
      } else {
        setErrorMsg("Ошибка при удалении");
      }
    });
  };

  useWebSocket('/app/webSocket', useCallback((message) => {
    if (message.type === 'cities_imported' || message.type === 'cities_updated' || message.type === 'city_updated' || message.type === 'city_deleted' || message.type === 'city_created') {
      reloadCities();
    }
  }, [reloadCities]));

  useEffect(() => {
    reloadCities();
  }, [currentPage, reloadCities]);

  // useEffect(() => {
  //   const intervalId = setInterval(() => {
  //     reloadCities();
  //   }, 5000);
  //   return () => clearInterval(intervalId);
  // }, [reloadCities]);

  return (
      <div>
        <Header />
        <div className="buttons">
          <Button onClick={() => setView("table")}>Список городов</Button>
          <Button onClick={() => setView("extra")}>
            Дополнительные возможности
          </Button>
          <Button onClick={() => setIsOpen(true)}>Добавить город</Button>
          <Button onClick={() => setJsonImportOpen(true)}>Импорт JSON</Button>
          <Button onClick={() => setImportHistoryOpen(true)}>История импорта</Button>
          <Button onClick={() => setManageEntitiesOpen(true)}>Губернатор и координаты</Button>
          <Modal
              isOpen={isOpen}
              onClose={() => setIsOpen(false)}
              reloadCities={reloadCities}
          />
          <ModalUpdate
              isOpen={updateModalOpen}
              onClose={() => {
                setUpdateModalOpen(false);
                setCityToEdit(null);
              }}
              reloadCities={reloadCities}
              cityToEdit={cityToEdit}
          />
          <JsonImportModal
              isOpen={jsonImportOpen}
              onClose={() => setJsonImportOpen(false)}
              reloadCities={reloadCities}
          />
          <ImportHistory
              isOpen={importHistoryOpen}
              onClose={() => setImportHistoryOpen(false)}
          />
          <ManageEntitiesModal
              isOpen={manageEntitiesOpen}
              onClose={() => setManageEntitiesOpen(false)}
          />
        </div>
        {view === "table" ? (
            <Table
                cities={cities}
                onDelete={handleDelete}
                onEdit={(city) => {
                  setCityToEdit(city);
                  setUpdateModalOpen(true);
                }}
                errorMsg={errorMsg}
                clearError={() => setErrorMsg("")}
                currentPage={currentPage}
                totalPages={totalPages}
                setCurrentPage={setCurrentPage}
            />
        ) : (
            <div>
              <CitiesWithTimezone />
              <MinPopulationCities />
              <OtherFunctions />
            </div>
        )}
      </div>
  );
}

export default App;
