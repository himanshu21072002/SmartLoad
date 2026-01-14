#!/bin/bash

# API Testing Script for Load Optimizer

BASE_URL="http://localhost:8080"
API_ENDPOINT="${BASE_URL}/api/v1/load-optimizer/optimize"

echo "======================================"
echo "Load Optimizer API Test Suite"
echo "======================================"
echo ""

# Test 1: Health Check
echo "Test 1: Health Check"
echo "--------------------"
curl -s "${BASE_URL}/actuator/health" | jq '.' || echo "Failed to connect"
echo ""
echo ""

# Test 2: Basic Request
echo "Test 2: Basic Optimization Request"
echo "-----------------------------------"
curl -s -X POST "${API_ENDPOINT}" \
  -H "Content-Type: application/json" \
  -d @sample-request.json | jq '.'
echo ""
echo ""

# Test 3: Complex Request
echo "Test 3: Complex Optimization Request"
echo "-------------------------------------"
curl -s -X POST "${API_ENDPOINT}" \
  -H "Content-Type: application/json" \
  -d @sample-request-complex.json | jq '.'
echo ""
echo ""

# Test 4: Empty Orders
echo "Test 4: Empty Orders Request"
echo "----------------------------"
curl -s -X POST "${API_ENDPOINT}" \
  -H "Content-Type: application/json" \
  -d '{
    "truck": {
      "id": "truck-empty",
      "max_weight_lbs": 44000,
      "max_volume_cuft": 3000
    },
    "orders": []
  }' | jq '.'
echo ""
echo ""

# Test 5: Invalid Request (should return 400)
echo "Test 5: Invalid Request (Missing truck ID)"
echo "-------------------------------------------"
curl -s -X POST "${API_ENDPOINT}" \
  -H "Content-Type: application/json" \
  -d '{
    "truck": {
      "max_weight_lbs": 44000,
      "max_volume_cuft": 3000
    },
    "orders": []
  }' | jq '.'
echo ""
echo ""

echo "======================================"
echo "Test Suite Complete"
echo "======================================"
