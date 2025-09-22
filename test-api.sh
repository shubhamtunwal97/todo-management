#!/bin/bash

# API Testing Script for TODO Management System

BASE_URL="http://localhost:8080/api/todos"
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo "============================================"
echo "TODO Management System - API Testing"
echo "============================================"

# Function to print test results
print_test() {
    if [ $1 -eq 0 ]; then
        echo -e "${GREEN}✓${NC} $2"
    else
        echo -e "${RED}✗${NC} $2"
    fi
}

# Test 1: Get all todos (should return empty array initially)
echo "Test 1: GET /api/todos"
response=$(curl -s -w "%{http_code}" -o /tmp/test_response $BASE_URL)
if [ "$response" = "200" ]; then
    print_test 0 "GET all todos - Status 200"
else
    print_test 1 "GET all todos - Expected 200, got $response"
fi

# Test 2: Create a new todo
echo "Test 2: POST /api/todos"
response=$(curl -s -w "%{http_code}" -o /tmp/test_response \
    -H "Content-Type: application/json" \
    -d '{"description":"Test todo from script","completionDate":"31.12.2023"}' \
    -X POST $BASE_URL)

if [ "$response" = "201" ]; then
    print_test 0 "POST create todo - Status 201"
    # Extract the ID from the response
    TODO_ID=$(cat /tmp/test_response | grep -o '"id":"[^"]*"' | cut -d'"' -f4)
    echo "Created todo with ID: $TODO_ID"
else
    print_test 1 "POST create todo - Expected 201, got $response"
    exit 1
fi

# Test 3: Get all todos again (should have one item)
echo "Test 3: GET /api/todos (after creation)"
response=$(curl -s -w "%{http_code}" -o /tmp/test_response $BASE_URL)
if [ "$response" = "200" ]; then
    count=$(cat /tmp/test_response | grep -o '"id"' | wc -l)
    if [ $count -gt 0 ]; then
        print_test 0 "GET all todos after creation - Found $count todos"
    else
        print_test 1 "GET all todos after creation - No todos found"
    fi
else
    print_test 1 "GET all todos after creation - Expected 200, got $response"
fi

# Test 4: Create another todo
echo "Test 4: POST /api/todos (second todo)"
response=$(curl -s -w "%{http_code}" -o /tmp/test_response \
    -H "Content-Type: application/json" \
    -d '{"description":"Second test todo","completionDate":"01.01.2024"}' \
    -X POST $BASE_URL)

if [ "$response" = "201" ]; then
    print_test 0 "POST create second todo - Status 201"
    TODO_ID2=$(cat /tmp/test_response | grep -o '"id":"[^"]*"' | cut -d'"' -f4)
    echo "Created second todo with ID: $TODO_ID2"
else
    print_test 1 "POST create second todo - Expected 201, got $response"
fi

# Test 5: Delete the first todo
echo "Test 5: DELETE /api/todos/$TODO_ID"
response=$(curl -s -w "%{http_code}" -o /tmp/test_response \
    -X DELETE $BASE_URL/$TODO_ID)

if [ "$response" = "204" ]; then
    print_test 0 "DELETE todo - Status 204"
else
    print_test 1 "DELETE todo - Expected 204, got $response"
fi

# Test 6: Try to delete non-existent todo
echo "Test 6: DELETE /api/todos/999 (non-existent)"
response=$(curl -s -w "%{http_code}" -o /tmp/test_response \
    -X DELETE $BASE_URL/999)

if [ "$response" = "404" ]; then
    print_test 0 "DELETE non-existent todo - Status 404"
else
    print_test 1 "DELETE non-existent todo - Expected 404, got $response"
fi

# Test 7: Create todo with invalid data
echo "Test 7: POST /api/todos (invalid data)"
response=$(curl -s -w "%{http_code}" -o /tmp/test_response \
    -H "Content-Type: application/json" \
    -d '{"description":"","completionDate":"31.12.2023"}' \
    -X POST $BASE_URL)

if [ "$response" = "400" ]; then
    print_test 0 "POST invalid todo - Status 400"
else
    print_test 1 "POST invalid todo - Expected 400, got $response"
fi

# Test 8: Get final state
echo "Test 8: GET /api/todos (final state)"
response=$(curl -s -w "%{http_code}" -o /tmp/test_response $BASE_URL)
if [ "$response" = "200" ]; then
    echo "Final todos:"
    cat /tmp/test_response | python3 -m json.tool 2>/dev/null || cat /tmp/test_response
    print_test 0 "GET final state - Status 200"
else
    print_test 1 "GET final state - Expected 200, got $response"
fi

# Cleanup
rm -f /tmp/test_response

echo ""
echo "============================================"
echo -e "${YELLOW}API Testing Complete!${NC}"
echo "============================================"
echo ""
echo "If all tests passed, your TODO Management API is working correctly!"
echo "You can now test the frontend at: http://localhost:4200"