import { useState } from "react";
import "./Modal.css";
import Input from "./Input";
import Button from "./Button";


function Modal({ isOpen, onClose, reloadCities }) {
    const [HandleCoordinates, setHandleCoordinates] = useState(false);
    const [HandlGovernor, setHandleGovernor] = useState(false);
    const [city, setCity] = useState({
        name: "",
        coordinates: {
            x: "",
            y: "",
        },
        area: "",
        population: "",
        establishmentDate: "",
        capital: "",
        metersAboveSeaLevel: "",
        timezone: "",
        agglomeration: "",
        climate: "",
        governor: {
            height: ""
        }

    });





    function handleChange(event) {
        const { name, value } = event.target;

        if (name === "coordinates.x" || name === "coordinates.y") {
            const variable = name.split(".")[1];
            setCity((prev) => ({
                ...prev,
                coordinates: { ...prev.coordinates, [variable]: value },
            }));
        } else if (name === "governor.height") {
            setCity((prev) => ({
                ...prev,
                governor: { ...prev.governor, height: value }
            }));
        } else {
            setCity((prev) => ({
                ...prev,
                [name]: value,
            }));
        }
    }


    function handleSelectCoordinates(event) {
        const [x, y] = event.target.value.split(",");
        setCity((prev) => ({
            ...prev,
            coordinates: { x, y },
        }));
    }

    function handleSelectGovernor(event) {
        setCity((prev) => ({
            ...prev,
            governor: { ...prev.governor, height: event.target.value }
        }));
    }


    const handleSubmit = () => {
        const cityData = {
            name: city.name,
            coordinates: {
                id: null, // Или другое значение, если нужно
                x: parseInt(city.coordinates.x),
                y: parseInt(city.coordinates.y)
            },
            creationDate: new Date().toISOString(),
            area: parseFloat(city.area),
            population: parseInt(city.population),
            establishmentDate: city.establishmentDate,
            capital: city.capital.toLowerCase() === "true" || city.capital === "1",
            metersAboveSeaLevel: parseFloat(city.metersAboveSeaLevel),
            timezone: parseFloat(city.timezone),
            agglomeration: parseFloat(city.agglomeration),
            climate: {
                climate: city.climate
            },
            governor: {
                height: parseFloat(city.governor.height)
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
                    reloadCities();
                    setCity({
                        name: "",
                        coordinates: { x: "", y: "" },
                        area: "",
                        population: "",
                        establishmentDate: "",
                        capital: "",
                        metersAboveSeaLevel: "",
                        timezone: "",
                        agglomeration: "",
                        climate: "",
                        governor: { height: "" }
                    });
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
                <div className="modal-fields">
                    <div>
                        <h2>Введите name</h2>
                        <Input name="name" value={city.name} onChange={handleChange}/>
                        <h2>Введите area</h2>
                        <Input name="area" value={city.area} onChange={handleChange}/>
                        <h2>Введите population</h2>
                        <Input name="population" value={city.population} onChange={handleChange}/>
                        <h2>Введите establishmentDate</h2>
                        <Input name="establishmentDate" value={city.establishmentDate} onChange={handleChange}/>
                        <h2>Введите capital (true/false или 1/0)</h2>
                        <Input name="capital" value={city.capital} onChange={handleChange}/>
                        <h2>Введите metersAboveSeaLevel</h2>
                        <Input name="metersAboveSeaLevel" value={city.metersAboveSeaLevel} onChange={handleChange}/>
                        <h2>Введите timezone</h2>
                        <Input name="timezone" value={city.timezone} onChange={handleChange}/>
                        <h2>Введите agglomeration</h2>
                        <Input name="agglomeration" value={city.agglomeration} onChange={handleChange}/>
                        <h2>Введите climate</h2>
                        <Input name="climate" value={city.climate} onChange={handleChange}/>
                    </div>
                    {/* Правая колонка: coordinates и governor друг под другом */}
                    <div className="right-column">
                        <div className="coordinates-block">
                            <Button
                                style={{ backgroundColor: "blue", color: "white" }}
                                onClick={() => setHandleCoordinates((value) => !value)}
                            >
                                Поменять формат ввода
                            </Button>
                            {HandleCoordinates ? (
                                <div name="input_coordinate">
                                    <h2>Введите coordinates X</h2>
                                    <Input
                                        name="coordinates.x"
                                        value={city.coordinates.x}
                                        onChange={handleChange}
                                    />
                                    <h2>Введите coordinates Y</h2>
                                    <Input
                                        name="coordinates.y"
                                        value={city.coordinates.y}
                                        onChange={handleChange}
                                    />
                                </div>
                            ) : (
                                <div>
                                    <h2>Выберите координаты</h2>
                                    <select
                                        value={`${city.coordinates.x},${city.coordinates.y}`}
                                        onChange={handleSelectCoordinates}
                                    >
                                        <option value=",">Выберите...</option>
                                    </select>
                                </div>
                            )}
                        </div>
                        <div className="governor_block">
                            <Button
                                style={{ backgroundColor: "blue", color: "white" }}
                                onClick={() => setHandleGovernor((value) => !value)}
                            >
                                Поменять формат ввода
                            </Button>
                            {HandlGovernor ? (
                                <div name="input_governor">
                                    <h2>Введите governor</h2>
                                    <Input
                                        name="governor.height"
                                        value={city.governor.height}
                                        onChange={handleChange}
                                    />
                                </div>
                            ) : (
                                <div>
                                    <h2>Выберите governor</h2>
                                    <select
                                        value={city.governor.height}
                                        onChange={handleSelectGovernor}
                                    >
                                        <option value=",">Выберите...</option>
                                    </select>
                                </div>
                            )}
                        </div>
                    </div>
                </div>
                <div className="buttons">
                    <Button onClick={onClose}>Закрыть окно</Button>
                    <Button onClick={handleSubmit}>Отправить</Button>
                </div>
            </div>
        </div>
    ) : null;
}


export default Modal;