<?php
// RentMate AI Properties Benchmark
declare(strict_types=1);

$urls = [
    'Initial Page 1 (limit=10)' => 'http://127.0.0.1:8000/api/properties/index.php?limit=10&page=1',
    'Page 2 (limit=10)' => 'http://127.0.0.1:8000/api/properties/index.php?limit=10&page=2',
    'Location: Poonamallee' => 'http://127.0.0.1:8000/api/properties/index.php?location=Poonamallee&limit=10',
    'Location: T. Nagar' => 'http://127.0.0.1:8000/api/properties/index.php?location=T.+Nagar&limit=10',
    'Location: Anna Nagar' => 'http://127.0.0.1:8000/api/properties/index.php?location=Anna+Nagar&limit=10',
    'Location: West Tambaram' => 'http://127.0.0.1:8000/api/properties/index.php?location=West+Tambaram&limit=10',
    'Location: Tambaram' => 'http://127.0.0.1:8000/api/properties/index.php?location=Tambaram&limit=10'
];

echo "=== RENTMATE AI PROPERTIES API BENCHMARK ===\n\n";

foreach ($urls as $name => $url) {
    $start = microtime(true);
    $ctx = stream_context_create(['http' => ['timeout' => 5]]);
    $raw = @file_get_contents($url, false, $ctx);
    $durationMs = round((microtime(true) - $start) * 1000, 2);

    if ($raw !== false) {
        $json = json_decode($raw, true);
        $count = count($json['data']['properties'] ?? []);
        $total = $json['data']['pagination']['total'] ?? 0;
        $page = $json['data']['pagination']['page'] ?? 0;
        $hasMore = ($json['data']['pagination']['hasMore'] ?? false) ? 'true' : 'false';
        printf(" [%6.2f ms] %-28s => Returned: %2d | Total in DB: %2d | Page: %d | hasMore: %s\n",
            $durationMs, $name, $count, $total, $page, $hasMore);
    } else {
        printf(" [ FAILED ] %-28s\n", $name);
    }
}

echo "\nBenchmark completed successfully.\n";
