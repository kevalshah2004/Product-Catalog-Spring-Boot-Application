import pika
import pandas as pd
from database import fetch_all_products, save_recommendations_to_db
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.metrics.pairwise import cosine_similarity

def train_and_save_recommendations(target_product_id):
    df = fetch_all_products()
    
    # We need at least 2 products to compare!
    if df is None or len(df) < 2:
        print(" ⚠️ Not enough products in DB to calculate recommendations.")
        return

    # Create the text features
    df['content'] = df['name'].fillna('') + " " + df['description'].fillna('') + " " + df['category_name'].fillna('')
    
    tfidf = TfidfVectorizer(stop_words='english', ngram_range=(1, 2))
    tfidf_matrix = tfidf.fit_transform(df['content'])
    cosine_sim = cosine_similarity(tfidf_matrix, tfidf_matrix)
    
    # Find the index of the product that was just updated
    try:
        # Convert incoming ID to int to match dataframe
        target_id = int(target_product_id)
        idx = df.index[df['id'] == target_id].tolist()[0]
        
        # Get similarity scores for this product against all others
        sim_scores = list(enumerate(cosine_sim[idx]))
        
        # Sort by score (highest first), excluding itself (the [0] item after sorting)
        sim_scores = sorted(sim_scores, key=lambda x: x[1], reverse=True)
        
        # Get top 3 similar product IDs (skipping the first one which is itself)
        top_indices = [i[0] for i in sim_scores[1:4]]
        recommended_ids = df['id'].iloc[top_indices].astype(str).tolist()
        
        # Join into a comma-separated string: "1,2,3"
        rec_str = ",".join(recommended_ids)
        
        # Save to MySQL
        save_recommendations_to_db(target_id, rec_str)
        print(f" ✅ ML SUCCESS: Product {target_id} is similar to IDs: {rec_str}")

    except Exception as e:
        print(f" ❌ ML ERROR for ID {target_product_id}: {e}")

def callback(ch, method, properties, body):
    product_id = body.decode()
    print(f" [x] RECEIVED SIGNAL: New update for Product ID {product_id}")
    train_and_save_recommendations(product_id)

def main():
    try:
        connection = pika.BlockingConnection(pika.ConnectionParameters(host='localhost'))
        channel = connection.channel()
        
        # CRITICAL: Added durable=True to match Spring Boot
        channel.queue_declare(queue='product.updates', durable=True)

        channel.basic_consume(
            queue='product.updates', 
            on_message_callback=callback, 
            auto_ack=True
        )

        print(' [*] ML Worker Active. Waiting for Spring Boot signals...')
        channel.start_consuming()
    except Exception as e:
        print(f" ❌ Connection Error: {e}")

if __name__ == '__main__':
    main()