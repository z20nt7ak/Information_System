import { useState } from "react";
import "./Modal.css";
import Input from "./Input";
import Button from "./Button";

function Modal({ isOpen, onClose }) {
    const [name, setName] = useState("");
    const [coordinatesX, setCoordinatesX] = useState("");
    const [coordinatesY, setCoordinatesY] = useState("");
    const [area, setArea] = useState("");
    const [population, setPopulation] = useState("");
    const [establishmentDate, setEstablishmentDate] = useState("");
    const [capital, setCapital] = useState("");
    const [metersAboveSeaLevel, setMetersAboveSeaLevel] = useState("");
    const [timezone, setTimezone] = useState("");
    const [agglomeration, setAgglomeration] = useState("");
    const [climate, setClimate] = useState("");
    const [governorHeight, setGovernorHeight] = useState("");

    const handleSubmit = () => {
        const cityData = {
            name,
            coordinates: {
                id: null,
                x: parseInt(coordinatesX),
                y: parseInt(coordinatesY)
            },
            creationDate: new Date().toISOString(),
            area: parseFloat(area),
            population: parseInt(population),
            establishmentDate,
            capital: capital.toLowerCase() === "true" || capital === "1",
            metersAboveSeaLevel: parseFloat(metersAboveSeaLevel),
            timezone: parseFloat(timezone),
            agglomeration: parseFloat(agglomeration),
            climate: {
                climate: climate
            },
            governor: {
                height: parseFloat(governorHeight)
            }
        };

        fetch("/app/api/cities", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(cityData)
        })
            .then(async response => {
                if (response.ok) {
                    alert("Город успешно добавлен");
                } else {
                    const errText = await response.text();
                    alert("Ошибка при добавлении города: " + errText);
                }
            })
            .catch(error => {
                alert("Ошибка сети или сервера: " + error);
            });
    };

    return isOpen ? (
        <div className="modal-overlay">
            <div className="modal-content">
                <h2>Введите name</h2>
                <Input value={name} onChange={e => setName(e.target.value)} />
                <h2>Введите coordinates X</h2>
                <Input value={coordinatesX} onChange={e => setCoordinatesX(e.target.value)} />
                <h2>Введите coordinates Y</h2>
                <Input value={coordinatesY} onChange={e => setCoordinatesY(e.target.value)} />
                <h2>Введите area</h2>
                <Input value={area} onChange={e => setArea(e.target.value)} />
                <h2>Введите population</h2>
                <Input value={population} onChange={e => setPopulation(e.target.value)} />
                <h2>Введите establishmentDate</h2>
                <Input value={establishmentDate} onChange={e => setEstablishmentDate(e.target.value)} />
                <h2>Введите capital (true/false или 1/0)</h2>
                <Input value={capital} onChange={e => setCapital(e.target.value)} />
                <h2>Введите metersAboveSeaLevel</h2>
                <Input value={metersAboveSeaLevel} onChange={e => setMetersAboveSeaLevel(e.target.value)} />
                <h2>Введите timezone</h2>
                <Input value={timezone} onChange={e => setTimezone(e.target.value)} />
                <h2>Введите agglomeration</h2>
                <Input value={agglomeration} onChange={e => setAgglomeration(e.target.value)} />
                <h2>Введите climate</h2>
                <Input value={climate} onChange={e => setClimate(e.target.value)} />
                <h2>Введите governor height</h2>
                <Input value={governorHeight} onChange={e => setGovernorHeight(e.target.value)} />
                <div className="buttons">
                    <Button onClick={onClose}>Закрыть окно</Button>
                    <Button onClick={handleSubmit}>Отправить</Button>
                </div>
            </div>
        </div>
    ) : null;
}

export default Modal;
