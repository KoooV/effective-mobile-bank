#!/bin/bash
mkdir -p certs
cd certs

echo "Generating private key..."
openssl genpkey -algorithm RSA -out private.pem -pkeyopt rsa_keygen_bits:2048

echo "Generating public key..."
openssl rsa -in private.pem -pubout -out public.pem

echo "Keys generated in ./certs"
cd ..

