import pandas as pd
from sqlalchemy import create_engine
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.metrics.pairwise import cosine_similarity

# Replace with your Spring Boot DB credentials
DB_URL = "mysql+pymysql://root:root@localhost:3306/your_db_name"
engine = create_engine(DB_URL)

class Recommender:
    def __init__(self):
        self.df = None
        self.cosine_sim = None
        self.tfidf = TfidfVectorizer(stop_words='english')

    def train(self):
        print("Training model...")
        # Pull data - mapping to your 'Products' and 'Category' models
        query = """
            SELECT p.id, p.name, p.description, c.name as category_name 
            FROM products p 
            JOIN categories c ON p.category_id = c.id
        """
        self.df = pd.read_sql(query, engine)
        
        # Combine text features
        self.df['features'] = self.df['name'] + " " + self.df['description'] + " " + self.df['category_name']
        
        tfidf_matrix = self.tfidf.fit_transform(self.df['features'])
        self.cosine_sim = cosine_similarity(tfidf_matrix, tfidf_matrix)
        print("Model trained!")

    def get_recommendations(self, product_id):
        if self.df is None: return []
        try:
            idx = self.df.index[self.df['id'] == product_id][0]
            sim_scores = list(enumerate(self.cosine_sim[idx]))
            sim_scores = sorted(sim_scores, key=lambda x: x[1], reverse=True)
            # Return top 5 IDs (excluding self)
            return self.df.iloc[[i[0] for i in sim_scores[1:6]]]['id'].tolist()
        except:
            return []

model = Recommender()