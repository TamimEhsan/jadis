# Jadis
Jadis is a simple Redis clone written in Java. 

## Features
- Uses Redis RESP Protocol
- Single-threaded Event Loop Architecture
- Supports Basic Redis Commands
   - Simple String Commands: `GET`, `SET`
   - List Commands: `LPUSH`, `RPUSH`, `LPOP`, `RPOP`, `LRANGE`, `LLEN`
   - Blocking List Commands: `BLPOP`
- Supports Replication 

## Getting Started
1. Clone the repository:
   ```bash
   git clone https://github.com/yourusername/jadis.git
   ```
1. Navigate to the project directory:
   ```bash
   cd jadis
   ```
1. Build the project:
   ```bash
   ./.codecrafters/compile.sh
   ```
1. Run the server:
   ```bash
   ./.codecrafters/run.sh
   ```
1. Connect to the server using a Redis client:
   ```bash
   redis-cli -h 127.0.0.1 -p 6379
   ```
You may want to download the Redis CLI tools for easier interaction with the server.

## Benchmarks
You can run benchmarks to test the performance of Jadis:
```bash
redis-benchmark -h 127.0.0.1 -p 6379 -c 50 -n 100000 -t set,get
```
**Jadis Benchmark Results:**
```
====== SET ======                                                   
  100000 requests completed in 3.20 seconds
  50 parallel clients
  3 bytes payload
  keep alive: 1
  multi-thread: no

Summary:
  throughput summary: 55803.57 requests per second
  latency summary (msec):
          avg       min       p50       p95       p99       max
        0.472     0.136     0.455     0.615     0.767     5.567

====== GET ======                                                   
  100000 requests completed in 2.59 seconds
  50 parallel clients
  3 bytes payload
  keep alive: 1
  multi-thread: no

Summary:
  throughput summary: 55617.35 requests per second
  latency summary (msec):
          avg       min       p50       p95       p99       max
        0.472     0.112     0.463     0.575     0.671     4.479
```

**Redis Benchmark Results:**
```
====== SET ======                                                   
  100000 requests completed in 1.30 seconds
  50 parallel clients
  3 bytes payload
  keep alive: 1
  host configuration "save": 3600 1 300 100 60 10000
  host configuration "appendonly": no
  multi-thread: no

Summary:
  throughput summary: 76982.29 requests per second
  latency summary (msec):
          avg       min       p50       p95       p99       max
        0.334     0.112     0.319     0.399     0.687     3.359

====== GET ======                                                   
  100000 requests completed in 1.28 seconds
  50 parallel clients
  3 bytes payload
  keep alive: 1
  host configuration "save": 3600 1 300 100 60 10000
  host configuration "appendonly": no
  multi-thread: no

Summary:
  throughput summary: 78369.91 requests per second
  latency summary (msec):
          avg       min       p50       p95       p99       max
        0.327     0.144     0.319     0.391     0.503     0.735
```

**Comparison:**
| Command | Jadis (req/sec) | Redis (req/sec) | multiplier |
|---------|-----------------|-----------------|------------|
| SET     | 55803.57        | 76982.29        | 0.725      |
| GET     | 55617.35        | 78369.91        | 0.710      |