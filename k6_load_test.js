import http from 'k6/http';
import { check } from 'k6';

export const options = {
    vus: 100,            // 100 virtual users
    iterations: 10000,   // 100 * 100 = 10,000 transactions
};


const USER_ID = 1;

export default function () {
    const payload = JSON.stringify({
        user_id: USER_ID,
        amount: 1000,
    });

    const headers = { 'Content-Type': 'application/json' };

    const res = http.post(`http://localhost:8080/api/transactions/credit`, payload, { headers });


    // ✅ Print actual status + response body for debugging
    //console.log(`VU ${__VU} ITER ${__ITER} → status=${res.status}, body=${res.body}`);

    check(res, {
        'status is 200': (r) => r.status === 200,
        'transaction succeeded': (r) => r.json('status') === 'SUCCESS',
    });

}
