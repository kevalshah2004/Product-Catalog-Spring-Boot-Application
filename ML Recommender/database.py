import pandas as pd
from sqlalchemy import create_engine, text

# Replace 'password' with your actual MySQL password
DB_URL = "mysql+pymysql://root:root@localhost:3306/backendproject"
engine = create_engine(DB_URL)

def fetch_all_products():
    # Matching your schema: p.name and c.name
    query = """
        SELECT p.id, p.name, p.description, c.name as category_name 
        FROM products p 
        LEFT JOIN category c ON p.category_id = c.id
    """
    try:
        return pd.read_sql(query, engine)
    except Exception as e:
        print(f"❌ DB Fetch Error: {e}")
        return None

def save_recommendations_to_db(product_id, recommended_ids):
    rec_str = ",".join(map(str, recommended_ids))
    query = text("""
        INSERT INTO product_recommendations (product_id, recommended_ids) 
        VALUES (:p_id, :r_ids) 
        ON DUPLICATE KEY UPDATE recommended_ids = :r_ids
    """)
    with engine.connect() as conn:
        conn.execute(query, {"p_id": product_id, "r_ids": rec_str})
        conn.commit()