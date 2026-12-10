Вернуть массив объектов, значение поля timezone которых меньше заданного.

CREATE OR REPLACE FUNCTION get_cities_with_timezone(timezone_number INTEGER)
RETURNS SETOF cities AS $$
BEGIN
  RETURN QUERY
    SELECT * FROM cities
    WHERE timezone < timezone_number;
END;
$$ LANGUAGE plpgsql;


SELECT get_cities_with_timezone(11)