CREATE OR REPLACE FUNCTION get_distance_to_max_area_city()
RETURNS DOUBLE PRECISION
AS $$
DECLARE
  coordx DOUBLE PRECISION;
  coordy DOUBLE PRECISION;
BEGIN
  SELECT coordinates.x, coordinates.y
  INTO coordx, coordy
  FROM cities
  JOIN coordinates ON cities.coordinates_id = coordinates.id
  WHERE cities.area = (SELECT MAX(area) FROM cities);
  RETURN sqrt(power(coordx, 2) + power(coordy, 2));
END;
$$ LANGUAGE plpgsql;

SELECT get_distance_to_max_area_city()