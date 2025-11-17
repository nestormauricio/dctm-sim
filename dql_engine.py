import sqlite3
import re

DB_PATH = "repo.db"


# -------------------------------------------------------
# UTILIDAD DE CONEXIÓN
# -------------------------------------------------------
def get_conn():
    conn = sqlite3.connect(DB_PATH)
    conn.row_factory = sqlite3.Row
    return conn


# -------------------------------------------------------
# FUNCIÓN PRINCIPAL
# -------------------------------------------------------
def ejecutar_dql(query: str):
    """
    Motor DQL básico similar al de Documentum.
    Soporta:
      - SELECT * FROM dm_document
      - WHERE campo = 'valor'
      - WHERE campo LIKE 'abc%'
      - AND para combinar condiciones
    """
    query_original = query  # guardamos para debugging
    query = query.strip().lower()

    # ---------------------------------------------------
    # Validación básica
    # ---------------------------------------------------
    if not query.startswith("select"):
        return {"error": "Solo se soportan SELECT en este simulador"}

    # Extraer tabla
    match = re.search(r"from\s+(\w+)", query)
    if not match:
        return {"error": "Consulta DQL inválida: falta FROM"}

    tabla = match.group(1)

    if tabla != "dm_document":
        return {"error": f"Tabla '{tabla}' no soportada en el simulador"}

    # -------------------------------------------------------------------
    # Extraer cláusula WHERE (si existe)
    # -------------------------------------------------------------------
    where_match = re.search(r"where\s+(.+)$", query)

    sql = f"SELECT * FROM {tabla}"
    params = []

    if where_match:
        condiciones_raw = where_match.group(1)

        # Separamos por AND
        partes = [p.strip() for p in condiciones_raw.split("and")]

        sql_where = []

        for cond in partes:
            # campo = 'valor'
            equal_match = re.match(r"(\w+)\s*=\s*'([^']*)'", cond)
            if equal_match:
                campo, valor = equal_match.groups()
                sql_where.append(f"{campo} = ?")
                params.append(valor)
                continue

            # campo like 'valor%'
            like_match = re.match(r"(\w+)\s+like\s+'([^']*)'", cond)
            if like_match:
                campo, valor = like_match.groups()
                sql_where.append(f"{campo} LIKE ?")
                params.append(valor)
                continue

            return {"error": f"Condición no soportada: {cond}"}

        sql += " WHERE " + " AND ".join(sql_where)

    # -------------------------------------------------------------------
    # Ejecutar en SQLite
    # -------------------------------------------------------------------
    try:
        conn = get_conn()
        cur = conn.cursor()
        rows = cur.execute(sql, params).fetchall()
        conn.close()
    except Exception as e:
        return {"error": f"Error al ejecutar SQL traducido: {e}"}

    # Convertir a JSON Documentum-like
    resultado = [dict(r) for r in rows]

    return {
        "dql": query_original,
        "sql_traducido": sql,
        "parametros": params,
        "resultados": resultado
    }


















# import sqlite3
# import re

# DB_PATH = "repo.db"

# def ejecutar_dql(query: str):
#     """
#     Motor DQL simulado.
#     Soporta:
#       - SELECT campos
#       - FROM dm_document
#       - WHERE ( = , LIKE )
#       - ORDER BY
#       - COUNT()

#     TODO: ampliar a carpetas, usuarios, relaciones, versiones…
#     """

#     conn = sqlite3.connect(DB_PATH)
#     conn.row_factory = sqlite3.Row
#     cursor = conn.cursor()

#     # ---------- PARSEO BÁSICO ----------
#     q = query.strip().lower()

#     # Campos seleccionados
#     campos = re.search(r"select (.+?) from", q)
#     campos = campos.group(1).strip() if campos else "*"

#     # Tabla
#     tabla = re.search(r"from (\w+)", q)
#     tabla = tabla.group(1).strip() if tabla else None

#     if tabla != "dm_document":
#         return {"error": f"Tabla no soportada aún: {tabla}"}

#     # WHERE condicional
#     where = ""
#     m_where = re.search(r"where (.+?)( order by|$)", q)
#     if m_where:
#         where = m_where.group(1).strip()
#         where = where.replace(" like ", " LIKE ")
#         where = where.replace(" = ", " = ")

#     # ORDER BY
#     order_by = ""
#     m_order = re.search(r"order by (.+)$", q)
#     if m_order:
#         order_by = "ORDER BY " + m_order.group(1).strip()

#     # ---------- GENERAR SQL AL ESTILO SQLITE ----------
#     sql = f"SELECT {campos} FROM {tabla}"

#     if where:
#         sql += f" WHERE {where}"

#     if order_by:
#         sql += f" {order_by}"

#     # Para COUNT()
#     if "count(" in campos:
#         row = cursor.execute(sql).fetchone()
#         return {"count": row[0]}

#     # Ejecutar
#     rows = cursor.execute(sql).fetchall()
#     conn.close()

#     # Convertir filas a dict
#     resultados = [dict(r) for r in rows]
#     return resultados