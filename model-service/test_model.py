import pytest
import json
from app import app

@pytest.fixture
def client():
    app.config['TESTING'] = True
    with app.test_client() as client:
        yield client

def test_health_endpoint(client):
    """Test health check endpoint"""
    response = client.get('/health')
    assert response.status_code == 200
    data = json.loads(response.data)
    assert data['status'] == 'UP'
    assert data['service'] == 'fraud-ml-model'

def test_predict_endpoint(client):
    """Test prediction endpoint"""
    transaction_data = {
        'amount': 5000,
        'merchant': 'Test Store',
        'category': 'electronics'
    }
    response = client.post('/predict',
                          data=json.dumps(transaction_data),
                          content_type='application/json')
    assert response.status_code == 200
    data = json.loads(response.data)
    assert 'ml_risk_score' in data
    assert 'model_version' in data
    assert 'confidence' in data
    assert 0 <= data['ml_risk_score'] <= 100
    assert 0 <= data['confidence'] <= 1

def test_predict_high_amount(client):
    """Test prediction with high amount"""
    transaction_data = {
        'amount': 15000
    }
    response = client.post('/predict',
                          data=json.dumps(transaction_data),
                          content_type='application/json')
    assert response.status_code == 200
    data = json.loads(response.data)
    # High amounts should generally produce higher scores
    assert 'ml_risk_score' in data
