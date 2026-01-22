#!/bin/bash

# Test script for Authentication/Authorization Framework
# This script tests all endpoints with different user roles

BASE_URL="http://localhost:8081"

echo "========================================="
echo "Authentication/Authorization Test Suite"
echo "========================================="
echo ""

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

test_endpoint() {
    local user=$1
    local endpoint=$2
    local expected_status=$3
    local description=$4
    
    if [ -z "$user" ]; then
        response=$(curl -s -w "\n%{http_code}" "$BASE_URL$endpoint")
    else
        response=$(curl -s -w "\n%{http_code}" -H "X-User-Id: $user" "$BASE_URL$endpoint")
    fi
    
    status=$(echo "$response" | tail -n 1)
    body=$(echo "$response" | head -n -1)
    
    if [ "$status" = "$expected_status" ]; then
        echo -e "${GREEN}✓${NC} $description"
        if [ "$status" = "200" ] && [ -n "$body" ]; then
            echo "  Response: $body" | head -c 100
            echo "..."
        fi
    else
        echo -e "${RED}✗${NC} $description (Expected: $expected_status, Got: $status)"
    fi
    echo ""
}

echo "=== Test 1: Admin User (Full Access) ==="
test_endpoint "admin-user" "/api/admin/groups" "200" "Admin accessing all groups"
test_endpoint "admin-user" "/api/admin/repositories" "200" "Admin accessing all repositories"
test_endpoint "admin-user" "/api/admin/users" "200" "Admin accessing all users"

echo "=== Test 2: Owner User (Group-Scoped Access) ==="
test_endpoint "owner-user" "/api/owner/groups" "200" "Owner accessing groups (filtered to Engineering)"
test_endpoint "owner-user" "/api/owner/repositories" "200" "Owner accessing repositories (filtered to Engineering)"
test_endpoint "owner-user" "/api/admin/groups" "403" "Owner trying to access admin endpoint (should fail)"

echo "=== Test 3: Developer User (Repository-Scoped Access) ==="
test_endpoint "dev-user" "/api/developer/repositories" "200" "Developer accessing repositories (filtered to assigned)"
test_endpoint "dev-user" "/api/developer/repositories/1" "200" "Developer accessing assigned repository"
test_endpoint "dev-user" "/api/developer/repositories/3" "404" "Developer accessing non-assigned repository (should fail)"
test_endpoint "dev-user" "/api/admin/groups" "403" "Developer trying to access admin endpoint (should fail)"
test_endpoint "dev-user" "/api/owner/groups" "403" "Developer trying to access owner endpoint (should fail)"

echo "=== Test 4: No Authentication ==="
test_endpoint "" "/api/admin/groups" "403" "No X-User-Id header (should fail)"
test_endpoint "" "/api/developer/repositories" "403" "No authentication (should fail)"

echo "=== Test 5: Data Filtering Verification ==="
echo -e "${YELLOW}Admin sees all groups:${NC}"
curl -s -H "X-User-Id: admin-user" "$BASE_URL/api/admin/groups" | jq -r '.[] | .name'
echo ""

echo -e "${YELLOW}Owner sees only Engineering group:${NC}"
curl -s -H "X-User-Id: owner-user" "$BASE_URL/api/owner/groups" | jq -r '.[] | .name'
echo ""

echo -e "${YELLOW}Admin sees all 4 repositories:${NC}"
curl -s -H "X-User-Id: admin-user" "$BASE_URL/api/admin/repositories" | jq -r '.[] | .name'
echo ""

echo -e "${YELLOW}Owner sees only Engineering repositories (2):${NC}"
curl -s -H "X-User-Id: owner-user" "$BASE_URL/api/owner/repositories" | jq -r '.[] | .name'
echo ""

echo -e "${YELLOW}Developer sees only assigned repositories (2):${NC}"
curl -s -H "X-User-Id: dev-user" "$BASE_URL/api/developer/repositories" | jq -r '.[] | .name'
echo ""

echo "========================================="
echo "Test Suite Complete"
echo "========================================="
