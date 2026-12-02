<?php
// RentMate AI - Tamil Nadu 38 Districts, Cities & Localities Seeder
declare(strict_types=1);

require_once __DIR__ . '/../config/database.php';

$pdo = Database::getConnection();

// 1. Create normalized locations table with indexes & unique constraint
$pdo->exec("
CREATE TABLE IF NOT EXISTS locations (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    state VARCHAR(80) NOT NULL DEFAULT 'Tamil Nadu',
    district VARCHAR(100) NOT NULL,
    city VARCHAR(100) NOT NULL,
    locality VARCHAR(120) NOT NULL DEFAULT '',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uniq_state_dist_city_loc (state, district, city, locality),
    INDEX idx_loc_state (state),
    INDEX idx_loc_district (district),
    INDEX idx_loc_city (city),
    INDEX idx_loc_locality (locality)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
");

// 2. Ensure properties table has district & locality columns + indexes
$propCols = [
    'state' => "VARCHAR(80) NOT NULL DEFAULT 'Tamil Nadu'",
    'district' => "VARCHAR(100) DEFAULT 'Chennai'",
    'locality' => "VARCHAR(120) DEFAULT ''"
];
foreach ($propCols as $col => $def) {
    try {
        $pdo->exec("ALTER TABLE properties ADD COLUMN IF NOT EXISTS {$col} {$def}");
    } catch (Exception $e) {}
}
foreach (['idx_prop_district' => 'district', 'idx_prop_city' => 'city', 'idx_prop_locality' => 'locality'] as $idx => $col) {
    try {
        $pdo->exec("CREATE INDEX {$idx} ON properties ({$col})");
    } catch (Exception $e) {}
}

// 3. All 38 Districts of Tamil Nadu with major cities/towns and key localities
$tnData = [
    'Ariyalur' => ['Ariyalur' => ['Ariyalur Town', 'Jayankondam', 'Sendurai', 'Udayarpalayam']],
    'Chengalpattu' => [
        'Tambaram' => ['Tambaram', 'West Tambaram', 'East Tambaram', 'Selaiyur', 'Chitlapakkam'],
        'Chromepet' => ['Chromepet', 'Hastinapuram', 'Nemilichery'],
        'Pallavaram' => ['Pallavaram', 'Pozhichalur', 'Pammal', 'Anakaputhur'],
        'Chengalpattu' => ['Chengalpattu Town', 'Maraimalai Nagar', 'Guduvanchery', 'Urapakkam'],
        'OMR' => ['Kelambakkam', 'Siruseri', 'Padur', 'Navalur']
    ],
    'Chennai' => [
        'Chennai' => [
            'T. Nagar', 'Anna Nagar', 'Velachery', 'Porur', 'OMR', 'Adyar', 'Guindy',
            'Mylapore', 'Nungambakkam', 'Kodambakkam', 'Thiruvanmiyur', 'Sholinganallur',
            'Perungudi', 'Madipakkam', 'Tambaram', 'Chromepet', 'Pallavaram', 'Poonamallee'
        ]
    ],
    'Coimbatore' => [
        'Coimbatore' => ['RS Puram', 'Gandhipuram', 'Peelamedu', 'Saibaba Colony', 'Saravanampatti', 'Race Course'],
        'Pollachi' => ['Pollachi Town', 'Mahalingapuram'],
        'Mettupalayam' => ['Mettupalayam Town']
    ],
    'Cuddalore' => ['Cuddalore' => ['Cuddalore Town', 'Chidambaram', 'Neyveli', 'Panruti', 'Vriddhachalam']],
    'Dharmapuri' => ['Dharmapuri' => ['Dharmapuri Town', 'Harur', 'Palacode', 'Pennagaram']],
    'Dindigul' => ['Dindigul' => ['Dindigul Town', 'Palani', 'Kodaikanal', 'Oddanchatram']],
    'Erode' => ['Erode' => ['Erode Town', 'Perundurai', 'Gobichettipalayam', 'Bhavani', 'Sathyamangalam']],
    'Kallakurichi' => ['Kallakurichi' => ['Kallakurichi Town', 'Tirukoilur', 'Ulundurpet', 'Sankarapuram']],
    'Kancheepuram' => ['Kancheepuram' => ['Kancheepuram Town', 'Sriperumbudur', 'Walajabad', 'Oragadam']],
    'Kanyakumari' => ['Nagercoil' => ['Nagercoil Town', 'Marthandam', 'Kanyakumari', 'Colachel', 'Thuckalay']],
    'Karur' => ['Karur' => ['Karur Town', 'Kulithalai', 'Aravakurichi', 'Krishnarayapuram']],
    'Krishnagiri' => ['Hosur' => ['Hosur Town', 'SIPCOT', 'Bagalur'], 'Krishnagiri' => ['Krishnagiri Town', 'Denkanikottai']],
    'Madurai' => ['Madurai' => ['Anna Nagar Madurai', 'KK Nagar Madurai', 'Mattuthavani', 'Goripalayam', 'Thiruparankundram', 'Melur']],
    'Mayiladuthurai' => ['Mayiladuthurai' => ['Mayiladuthurai Town', 'Sirkazhi', 'Kuthalam', 'Tharangambadi']],
    'Nagapattinam' => ['Nagapattinam' => ['Nagapattinam Town', 'Velankanni', 'Vedaranyam', 'Kilvelur']],
    'Namakkal' => ['Namakkal' => ['Namakkal Town', 'Rasipuram', 'Tiruchengode', 'Paramathi Velur']],
    'Nilgiris' => ['Ooty' => ['Udhagamandalam', 'Coonoor', 'Kotagiri', 'Gudalur']],
    'Perambalur' => ['Perambalur' => ['Perambalur Town', 'Kunnam', 'Veppanthattai']],
    'Pudukkottai' => ['Pudukkottai' => ['Pudukkottai Town', 'Aranthangi', 'Alangudi', 'Iluppur']],
    'Ramanathapuram' => ['Ramanathapuram' => ['Ramanathapuram Town', 'Rameswaram', 'Paramakudi', 'Kilakarai']],
    'Ranipet' => ['Ranipet' => ['Ranipet Town', 'Arcot', 'Walajapet', 'Arakkonam']],
    'Salem' => ['Salem' => ['Fairlands', 'Hasthampatti', 'Ammapet', 'Attur', 'Mettur', 'Omalur']],
    'Sivaganga' => ['Sivaganga' => ['Sivaganga Town', 'Karaikudi', 'Devakottai', 'Manamadurai']],
    'Tenkasi' => ['Tenkasi' => ['Tenkasi Town', 'Courtallam', 'Sankarankovil', 'Shenkottai']],
    'Thanjavur' => ['Thanjavur' => ['Thanjavur Town', 'Kumbakonam', 'Pattukkottai', 'Orathanadu']],
    'Theni' => ['Theni' => ['Theni Town', 'Periyakulam', 'Bodinayakanur', 'Cumbum']],
    'Thoothukudi' => ['Thoothukudi' => ['Thoothukudi Town', 'Kovilpatti', 'Tiruchendur', 'Kayalpattinam']],
    'Tiruchirappalli' => ['Trichy' => ['Thillai Nagar', 'Srirangam', 'KK Nagar Trichy', 'Cantonment', 'Manapparai', 'Lalgudi']],
    'Tirunelveli' => ['Tirunelveli' => ['Palayamkottai', 'Tirunelveli Town', 'Vannarpettai', 'Ambasamudram']],
    'Tirupathur' => ['Tirupathur' => ['Tirupathur Town', 'Vaniyambadi', 'Ambur', 'Jolarpettai']],
    'Tiruppur' => ['Tiruppur' => ['Tiruppur Town', 'Avinashi', 'Palladam', 'Udumalaipettai', 'Dharapuram']],
    'Tiruvallur' => [
        'Poonamallee' => ['Poonamallee', 'Kattupakkam', 'Kumananchavadi', 'Nazarathpettai'],
        'Avadi' => ['Avadi', 'Pattabiram', 'Thirumullaivoyal'],
        'Ambattur' => ['Ambattur', 'Korattur', 'Mogappair'],
        'Tiruvallur' => ['Tiruvallur Town', 'Tiruttani', 'Gummidipoondi']
    ],
    'Tiruvannamalai' => ['Tiruvannamalai' => ['Tiruvannamalai Town', 'Arani', 'Cheyyar', 'Polur']],
    'Tiruvarur' => ['Tiruvarur' => ['Tiruvarur Town', 'Mannargudi', 'Thiruthuraipoondi', 'Nannilam']],
    'Vellore' => ['Vellore' => ['Katpadi', 'Sathuvachari', 'Bagayam', 'Gudiyatham']],
    'Viluppuram' => ['Viluppuram' => ['Viluppuram Town', 'Tindivanam', 'Gingee', 'Vikravandi']],
    'Virudhunagar' => ['Virudhunagar' => ['Virudhunagar Town', 'Sivakasi', 'Rajapalayam', 'Aruppukottai', 'Sattur']]
];

$ins = $pdo->prepare("
    INSERT IGNORE INTO locations (state, district, city, locality)
    VALUES ('Tamil Nadu', :district, :city, :locality)
");

$inserted = 0;
foreach ($tnData as $district => $cities) {
    foreach ($cities as $city => $localities) {
        foreach ($localities as $locality) {
            $ins->execute([
                'district' => $district,
                'city' => $city,
                'locality' => $locality
            ]);
            $inserted += $ins->rowCount();
        }
    }
}

echo "Tamil Nadu 38 districts seeded. New rows inserted: {$inserted}\n";
