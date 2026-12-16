import http from 'k6/http';
import { check, sleep } from 'k6';

const BASE_URL = __ENV.RENTMATE_API_URL || 'http://127.0.0.1:8000/api';
const ALLOW_300 = __ENV.ALLOW_300_VU === 'true';

export const options = {
  stages: ALLOW_300
    ? [
        { duration: '20s', target: 10 },
        { duration: '30s', target: 50 },
        { duration: '30s', target: 100 },
        { duration: '30s', target: 300 },
        { duration: '20s', target: 0 },
      ]
    : [
        { duration: '15s', target: 10 },
        { duration: '20s', target: 50 },
        { duration: '20s', target: 100 },
        { duration: '15s', target: 0 },
      ],
  thresholds: {
    http_req_failed: ['rate<0.05'],
    http_req_duration: ['p(95)<1500'],
  },
};

export default function () {
  const props = http.get(`${BASE_URL}/properties/index.php?limit=10&page=1`);
  check(props, { 'properties 200': (r) => r.status === 200 });

  const locs = http.get(`${BASE_URL}/locations/index.php?action=cities&state=Tamil%20Nadu`);
  check(locs, { 'locations 200': (r) => r.status === 200 });

  sleep(0.5);
}
