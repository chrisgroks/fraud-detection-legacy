from flask import Flask, request, jsonify
import random
import logging

app = Flask(__name__)
logging.basicConfig(level=logging.INFO)

@app.route('/predict', methods=['POST'])
def predict():
    """
    Fake ML prediction endpoint
    In reality this would call a trained model
    """
    data = request.get_json()
    
    # Fake ML prediction - just return a random score
    # In a real system, this would use trained model weights
    ml_score = random.random() * 100
    
    # Add some variance based on input (to make it seem realistic)
    if data.get('amount', 0) > 10000:
        ml_score = min(ml_score + 20, 100)
    
    prediction = {
        'ml_risk_score': round(ml_score, 2),
        'model_version': '1.0.0',
        'confidence': round(random.uniform(0.7, 0.99), 2)
    }
    
    app.logger.info(f"Prediction made: {prediction}")
    return jsonify(prediction)

@app.route('/health', methods=['GET'])
def health():
    """Health check endpoint"""
    return jsonify({
        'status': 'UP',
        'service': 'fraud-ml-model'
    })

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5000, debug=True)
