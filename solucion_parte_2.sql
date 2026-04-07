-- ==============================================================================
-- PRUEBA TÉCNICA BTG PACTUAL - PARTE 2 (SQL)
-- ==============================================================================
-- Objetivo: Obtener los nombres de los clientes que tienen inscrito algún producto 
--           disponible solo en las sucursales que visitan.
--
-- Lógica utilizada:
-- 1. Partimos de la tabla Cliente e identificamos los productos a los que 
--    están inscritos (JOIN con tabla Inscripcion).
-- 2. Para cumplir con la condición "disponible solo en las sucursales que visitan",
--    utilizamos una doble negación (NOT EXISTS):
--    - "No debe existir una sucursal donde se ofrezca el producto..."
--    - "...y que a su vez, NO haya sido visitada por este cliente."
-- 3. Opcionalmente (pero recomendado), agregamos un EXISTS extra para asegurar 
--    que el producto realmente se ofrezca en al menos una sucursal y no 
--    devolver falsos positivos de productos "fantasma".
-- 4. Utilizamos DISTINCT para no repetir el nombre del cliente si cumple la 
--    condición con más de un producto.
-- ==============================================================================

SELECT DISTINCT 
    c.nombre, 
    c.apellidos
FROM 
    Cliente c
INNER JOIN 
    Inscripcion i ON c.id = i.idCliente
WHERE 
    -- Condición principal: No debe haber sucursales con el producto que el cliente no visite
    NOT EXISTS (
        SELECT 1
        FROM Disponibilidad d
        WHERE d.idProducto = i.idProducto
        -- Que el cliente no visite
        AND NOT EXISTS (
            SELECT 1
            FROM Visitan v
            WHERE v.idSucursal = d.idSucursal
              AND v.idCliente = c.id
        )
    )
    -- Condición adicional de seguridad: Asegurar que el producto esté disponible en alguna sucursal
    AND EXISTS (
        SELECT 1 
        FROM Disponibilidad d2 
        WHERE d2.idProducto = i.idProducto
    );
