#!/bin/bash
KAFKA_CONTAINER="recruitment-platform-kafka-1"
topics="user-created user-updated cv-uploaded cv-parsed job-published job-closed matching-requested matching-completed notification-requested analytics-event"
for topic in $topics; do
  docker exec $KAFKA_CONTAINER kafka-topics --create \
    --bootstrap-server localhost:9092 \
    --replication-factor 1 \
    --partitions 3 \
    --topic $topic \
    --if-not-exists
  echo "Topic: $topic"
done
