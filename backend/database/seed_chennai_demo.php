<?php
// RentMate AI - Seed Chennai Demo Rental Properties with Manager Details
declare(strict_types=1);

require_once __DIR__ . '/../config/database.php';

$pdo = Database::getConnection();

// Ensure columns exist
$columns = [
    'landlord_name' => "VARCHAR(150) DEFAULT NULL",
    'landlord_phone' => "VARCHAR(20) DEFAULT NULL",
    'property_type' => "VARCHAR(50) DEFAULT 'Apartment'",
    'bhk' => "INT DEFAULT 2",
    'bathrooms' => "INT DEFAULT 2",
    'area_sqft' => "DECIMAL(10,2) DEFAULT 1000.00",
    'furnishing' => "VARCHAR(50) DEFAULT 'Semi-Furnished'",
    'parking' => "VARCHAR(50) DEFAULT 'Covered'",
    'amenities' => "TEXT DEFAULT NULL",
    'is_demo' => "TINYINT(1) DEFAULT 0"
];

foreach ($columns as $col => $def) {
    try {
        $pdo->exec("ALTER TABLE properties ADD COLUMN IF NOT EXISTS {$col} {$def}");
    } catch (Exception $e) {
        // Ignored if already exists
    }
}

// 15 Sample Properties across Poonamallee, T. Nagar, Anna Nagar, West Tambaram, Tambaram
$demoProperties = [
    // POONAMALLEE
    [
        'title' => 'Poonamallee Green Residency [DEMO LISTING]',
        'location' => 'Poonamallee',
        'address' => 'Trunk Road, Poonamallee',
        'city' => 'Chennai',
        'unit_number' => 'Flat 201',
        'property_type' => 'Apartment',
        'bhk' => 2,
        'bathrooms' => 2,
        'area_sqft' => 950.00,
        'rent_amount' => 18000.00,
        'deposit_amount' => 54000.00,
        'furnishing' => 'Semi-Furnished',
        'parking' => 'Covered',
        'description' => '[DEMO LISTING - For project demonstration only] Well-ventilated 2 BHK apartment near Poonamallee Bus Terminus. Features modular kitchen, private balcony, inverter wiring, and 24/7 security.',
        'amenities' => 'Lift, Power Backup, 24x7 Security, Water Supply, Covered Parking, CCTV',
        'primary_image_url' => 'uploads/properties/demo_chennai_1.jpg',
        'landlord_name' => 'S. Ramanathan [DEMO MANAGER]',
        'landlord_phone' => '+91 98401 00001',
        'status' => 'Vacant'
    ],
    [
        'title' => 'Trunk Road Garden House [DEMO LISTING]',
        'location' => 'Poonamallee',
        'address' => 'Trunk Road, Poonamallee',
        'city' => 'Chennai',
        'unit_number' => 'House 12',
        'property_type' => 'House',
        'bhk' => 1,
        'bathrooms' => 1,
        'area_sqft' => 600.00,
        'rent_amount' => 9000.00,
        'deposit_amount' => 27000.00,
        'furnishing' => 'Unfurnished',
        'parking' => 'Open',
        'description' => '[DEMO LISTING - For project demonstration only] Affordable 1 BHK independent ground floor house in quiet residential neighborhood with 24hr sweet water and private entrance.',
        'amenities' => 'Independent Water Supply, Private Entrance, Two Wheeler Parking, Garden Space',
        'primary_image_url' => 'uploads/properties/demo_chennai_2.jpg',
        'landlord_name' => 'K. Sundaram [DEMO MANAGER]',
        'landlord_phone' => '+91 98401 00002',
        'status' => 'Vacant'
    ],
    [
        'title' => 'Poonamallee Grand Heights [DEMO LISTING]',
        'location' => 'Poonamallee',
        'address' => 'Bypass Road, Poonamallee',
        'city' => 'Chennai',
        'unit_number' => 'Flat 504',
        'property_type' => 'Apartment',
        'bhk' => 3,
        'bathrooms' => 3,
        'area_sqft' => 1400.00,
        'rent_amount' => 30000.00,
        'deposit_amount' => 90000.00,
        'furnishing' => 'Semi-Furnished',
        'parking' => 'Covered',
        'description' => '[DEMO LISTING - For project demonstration only] Spacious 3 BHK apartment in gated society with swimming pool, gym, children play area, and clubhouse.',
        'amenities' => 'Lift, Gym, Swimming Pool, Clubhouse, Power Backup, 24x7 Security, Covered Parking',
        'primary_image_url' => 'uploads/properties/demo_chennai_3.jpg',
        'landlord_name' => 'M. Priya [DEMO MANAGER]',
        'landlord_phone' => '+91 98401 00003',
        'status' => 'Vacant'
    ],

    // T. NAGAR
    [
        'title' => 'Usman Road Emerald Suites [DEMO LISTING]',
        'location' => 'T. Nagar',
        'address' => 'Usman Road, T. Nagar',
        'city' => 'Chennai',
        'unit_number' => 'Flat 302',
        'property_type' => 'Apartment',
        'bhk' => 2,
        'bathrooms' => 2,
        'area_sqft' => 900.00,
        'rent_amount' => 30000.00,
        'deposit_amount' => 90000.00,
        'furnishing' => 'Semi-Furnished',
        'parking' => 'Covered',
        'description' => '[DEMO LISTING - For project demonstration only] Elegant 2 BHK apartment in prime T. Nagar. 5 mins walk to Mambalam railway station, shopping hubs, and metro station.',
        'amenities' => 'Lift, Power Backup, 24x7 Security, CCTV, Covered Parking',
        'primary_image_url' => 'uploads/properties/demo_chennai_4.jpg',
        'landlord_name' => 'A. Venkatesh [DEMO MANAGER]',
        'landlord_phone' => '+91 98401 00004',
        'status' => 'Vacant'
    ],
    [
        'title' => 'Ranganathan Luxury Studio [DEMO LISTING]',
        'location' => 'T. Nagar',
        'address' => 'Ranganathan Street, T. Nagar',
        'city' => 'Chennai',
        'unit_number' => 'Studio 104',
        'property_type' => 'Apartment',
        'bhk' => 1,
        'bathrooms' => 1,
        'area_sqft' => 600.00,
        'rent_amount' => 19000.00,
        'deposit_amount' => 57000.00,
        'furnishing' => 'Furnished',
        'parking' => 'Open',
        'description' => '[DEMO LISTING - For project demonstration only] Fully furnished 1 BHK apartment with AC, smart TV, queen bed, refrigerator, microwave and high-speed Wi-Fi.',
        'amenities' => 'Fully Furnished, AC, Smart TV, Wi-Fi Ready, Lift, Security',
        'primary_image_url' => 'uploads/properties/demo_chennai_5.jpg',
        'landlord_name' => 'R. Meenakshi [DEMO MANAGER]',
        'landlord_phone' => '+91 98401 00005',
        'status' => 'Vacant'
    ],
    [
        'title' => 'Panagal Royal Residency [DEMO LISTING]',
        'location' => 'T. Nagar',
        'address' => 'Panagal Park, T. Nagar',
        'city' => 'Chennai',
        'unit_number' => 'Flat 601',
        'property_type' => 'Apartment',
        'bhk' => 3,
        'bathrooms' => 3,
        'area_sqft' => 1300.00,
        'rent_amount' => 55000.00,
        'deposit_amount' => 165000.00,
        'furnishing' => 'Semi-Furnished',
        'parking' => 'Covered',
        'description' => '[DEMO LISTING - For project demonstration only] Ultra-luxury 3 BHK apartment overlooking Panagal Park with Italian marble flooring, false ceiling, and twin car parking.',
        'amenities' => 'Twin Covered Parking, Gym, Lift, 100% Power Backup, Security, Intercom',
        'primary_image_url' => 'uploads/properties/demo_chennai_6.jpg',
        'landlord_name' => 'D. Karthik [DEMO MANAGER]',
        'landlord_phone' => '+91 98401 00006',
        'status' => 'Vacant'
    ],

    // ANNA NAGAR
    [
        'title' => 'Shanthi Colony View Apartment [DEMO LISTING]',
        'location' => 'Anna Nagar',
        'address' => 'Shanthi Colony, Anna Nagar',
        'city' => 'Chennai',
        'unit_number' => 'Flat 204',
        'property_type' => 'Apartment',
        'bhk' => 2,
        'bathrooms' => 2,
        'area_sqft' => 1200.00,
        'rent_amount' => 25000.00,
        'deposit_amount' => 75000.00,
        'furnishing' => 'Semi-Furnished',
        'parking' => 'Covered',
        'description' => '[DEMO LISTING - For project demonstration only] Serene 2 BHK apartment in prime Shanthi Colony near gourmet dining, shopping avenues, hospitals and top schools.',
        'amenities' => 'Lift, Covered Parking, Security, Power Backup, Garden, Intercom',
        'primary_image_url' => 'uploads/properties/demo_chennai_7.jpg',
        'landlord_name' => 'V. Rajesh [DEMO MANAGER]',
        'landlord_phone' => '+91 98401 00007',
        'status' => 'Vacant'
    ],
    [
        'title' => 'Anna Nagar West Compact Flat [DEMO LISTING]',
        'location' => 'Anna Nagar',
        'address' => '2nd Avenue, Anna Nagar',
        'city' => 'Chennai',
        'unit_number' => 'Flat 102',
        'property_type' => 'Apartment',
        'bhk' => 1,
        'bathrooms' => 1,
        'area_sqft' => 614.00,
        'rent_amount' => 14000.00,
        'deposit_amount' => 42000.00,
        'furnishing' => 'Unfurnished',
        'parking' => 'Open',
        'description' => '[DEMO LISTING - For project demonstration only] Well-maintained 1 BHK flat on 2nd Avenue with separate utility balcony, easy metro access and peaceful residential surroundings.',
        'amenities' => '24hr Water, Two Wheeler Parking, Security, Balcony, Rainwater Harvesting',
        'primary_image_url' => 'uploads/properties/demo_chennai_8.jpg',
        'landlord_name' => 'N. Lakshmi [DEMO MANAGER]',
        'landlord_phone' => '+91 98401 00008',
        'status' => 'Vacant'
    ],
    [
        'title' => 'Anna Nagar Tower Premium Residence [DEMO LISTING]',
        'location' => 'Anna Nagar',
        'address' => '12th Main Road, Anna Nagar',
        'city' => 'Chennai',
        'unit_number' => 'Flat 402',
        'property_type' => 'Apartment',
        'bhk' => 3,
        'bathrooms' => 3,
        'area_sqft' => 1400.00,
        'rent_amount' => 50000.00,
        'deposit_amount' => 150000.00,
        'furnishing' => 'Furnished',
        'parking' => 'Covered',
        'description' => '[DEMO LISTING - For project demonstration only] Premium fully furnished 3 BHK home near Anna Nagar Tower Park. Features Italian modular kitchen, leather sofas, ACs and high ceilings.',
        'amenities' => 'Fully Furnished, Central AC, Gym, Swimming Pool, Lift, 2 Car Parking, Power Backup',
        'primary_image_url' => 'uploads/properties/demo_chennai_9.jpg',
        'landlord_name' => 'B. Suresh [DEMO MANAGER]',
        'landlord_phone' => '+91 98401 00009',
        'status' => 'Vacant'
    ],

    // WEST TAMBARAM
    [
        'title' => 'Gandhi Road Cozy House [DEMO LISTING]',
        'location' => 'West Tambaram',
        'address' => 'Gandhi Road, West Tambaram',
        'city' => 'Chennai',
        'unit_number' => 'Ground Floor',
        'property_type' => 'House',
        'bhk' => 1,
        'bathrooms' => 1,
        'area_sqft' => 800.00,
        'rent_amount' => 12000.00,
        'deposit_amount' => 36000.00,
        'furnishing' => 'Unfurnished',
        'parking' => 'Open',
        'description' => '[DEMO LISTING - For project demonstration only] Independent 1 BHK ground floor house with garden space, independent borewell, and peaceful atmosphere.',
        'amenities' => 'Private Garden, Independent Borewell, Two Wheeler Parking',
        'primary_image_url' => 'uploads/properties/demo_chennai_10.jpg',
        'landlord_name' => 'T. Annamalai [DEMO MANAGER]',
        'landlord_phone' => '+91 98401 00010',
        'status' => 'Vacant'
    ],
    [
        'title' => 'Mudichur Greens House [DEMO LISTING]',
        'location' => 'West Tambaram',
        'address' => 'Mudichur Road, West Tambaram',
        'city' => 'Chennai',
        'unit_number' => 'House 7B',
        'property_type' => 'House',
        'bhk' => 2,
        'bathrooms' => 2,
        'area_sqft' => 900.00,
        'rent_amount' => 16000.00,
        'deposit_amount' => 48000.00,
        'furnishing' => 'Semi-Furnished',
        'parking' => 'Covered',
        'description' => '[DEMO LISTING - For project demonstration only] Modern 2 BHK house near Mudichur Road and Outer Ring Road with covered porch, modular kitchen and terrace access.',
        'amenities' => 'Covered Parking, Private Terrace Access, Inverter Backup',
        'primary_image_url' => 'uploads/properties/demo_chennai_11.jpg',
        'landlord_name' => 'G. Revathi [DEMO MANAGER]',
        'landlord_phone' => '+91 98401 00011',
        'status' => 'Vacant'
    ],
    [
        'title' => 'West Tambaram Lakeside Villa [DEMO LISTING]',
        'location' => 'West Tambaram',
        'address' => 'Lake View Street, West Tambaram',
        'city' => 'Chennai',
        'unit_number' => 'Villa 3',
        'property_type' => 'House',
        'bhk' => 3,
        'bathrooms' => 3,
        'area_sqft' => 1700.00,
        'rent_amount' => 18000.00,
        'deposit_amount' => 54000.00,
        'furnishing' => 'Semi-Furnished',
        'parking' => 'Covered',
        'description' => '[DEMO LISTING - For project demonstration only] Expansive 3 BHK independent house near lakeside. Features huge living room, 3 attached baths, terrace and covered car parking.',
        'amenities' => 'Private Terrace, Covered Car Parking, 24x7 Security, Garden, Modular Kitchen',
        'primary_image_url' => 'uploads/properties/demo_chennai_12.jpg',
        'landlord_name' => 'C. Balaji [DEMO MANAGER]',
        'landlord_phone' => '+91 98401 00012',
        'status' => 'Vacant'
    ],

    // TAMBARAM
    [
        'title' => 'GST Road Independent Haven [DEMO LISTING]',
        'location' => 'Tambaram',
        'address' => 'GST Road, Tambaram',
        'city' => 'Chennai',
        'unit_number' => 'House 44',
        'property_type' => 'House',
        'bhk' => 2,
        'bathrooms' => 2,
        'area_sqft' => 800.00,
        'rent_amount' => 15000.00,
        'deposit_amount' => 45000.00,
        'furnishing' => 'Semi-Furnished',
        'parking' => 'Covered',
        'description' => '[DEMO LISTING - For project demonstration only] Independent 2 BHK house with easy access to GST Road and Tambaram Railway Junction. Dedicated covered parking and rainwater harvesting.',
        'amenities' => 'Covered Parking, Rainwater Harvesting, Inverter Wiring, 24hr Water, CCTV',
        'primary_image_url' => 'uploads/properties/demo_chennai_13.jpg',
        'landlord_name' => 'J. Murugan [DEMO MANAGER]',
        'landlord_phone' => '+91 98401 00013',
        'status' => 'Vacant'
    ],
    [
        'title' => 'Tambaram Sanatorium Sky Suites [DEMO LISTING]',
        'location' => 'Tambaram',
        'address' => 'Sanatorium Road, Tambaram',
        'city' => 'Chennai',
        'unit_number' => 'Flat 305',
        'property_type' => 'Apartment',
        'bhk' => 2,
        'bathrooms' => 2,
        'area_sqft' => 900.00,
        'rent_amount' => 15000.00,
        'deposit_amount' => 45000.00,
        'furnishing' => 'Semi-Furnished',
        'parking' => 'Covered',
        'description' => '[DEMO LISTING - For project demonstration only] Modern 2 BHK apartment close to MEPZ SEZ, railway station and hospitals. Excellent ventilation and amenities.',
        'amenities' => 'Lift, Power Backup, Gym, 24x7 Security, Covered Parking, Intercom',
        'primary_image_url' => 'uploads/properties/demo_chennai_14.jpg',
        'landlord_name' => 'E. Sangeetha [DEMO MANAGER]',
        'landlord_phone' => '+91 98401 00014',
        'status' => 'Vacant'
    ],
    [
        'title' => 'East Tambaram Budget Cottage [DEMO LISTING]',
        'location' => 'Tambaram',
        'address' => 'Velachery Main Road, Tambaram',
        'city' => 'Chennai',
        'unit_number' => 'Ground Floor',
        'property_type' => 'House',
        'bhk' => 1,
        'bathrooms' => 1,
        'area_sqft' => 500.00,
        'rent_amount' => 8000.00,
        'deposit_amount' => 24000.00,
        'furnishing' => 'Unfurnished',
        'parking' => 'Open',
        'description' => '[DEMO LISTING - For project demonstration only] Budget-friendly 1 BHK home close to Madras Christian College (MCC) and bus stop. Ideal for students and young couples.',
        'amenities' => '24hr Water, Two Wheeler Parking, Separate EB Meter, Peaceful Neighborhood',
        'primary_image_url' => 'uploads/properties/demo_chennai_15.jpg',
        'landlord_name' => 'P. Muthukumar [DEMO MANAGER]',
        'landlord_phone' => '+91 98401 00015',
        'status' => 'Vacant'
    ]
];

// Clean up any old demo properties to avoid duplication
$cleanStmt = $pdo->prepare("DELETE FROM properties WHERE is_demo = 1 OR title LIKE '%[DEMO LISTING]%'");
$cleanStmt->execute();

$insertSql = "
    INSERT INTO properties (
        landlord_id, landlord_name, landlord_phone, title, address, city, unit_number, property_type,
        bhk, bathrooms, area_sqft, rent_amount, deposit_amount,
        furnishing, parking, description, amenities, primary_image_url, status, is_demo
    ) VALUES (
        :landlord_id, :landlord_name, :landlord_phone, :title, :address, :city, :unit_number, :property_type,
        :bhk, :bathrooms, :area_sqft, :rent_amount, :deposit_amount,
        :furnishing, :parking, :description, :amenities, :primary_image_url, :status, 1
    )
";

$stmt = $pdo->prepare($insertSql);
$insertedCount = 0;

foreach ($demoProperties as $prop) {
    $stmt->execute([
        'landlord_id' => 1,
        'landlord_name' => $prop['landlord_name'],
        'landlord_phone' => $prop['landlord_phone'],
        'title' => $prop['title'],
        'address' => $prop['address'],
        'city' => $prop['city'],
        'unit_number' => $prop['unit_number'],
        'property_type' => $prop['property_type'],
        'bhk' => $prop['bhk'],
        'bathrooms' => $prop['bathrooms'],
        'area_sqft' => $prop['area_sqft'],
        'rent_amount' => $prop['rent_amount'],
        'deposit_amount' => $prop['deposit_amount'],
        'furnishing' => $prop['furnishing'],
        'parking' => $prop['parking'],
        'description' => $prop['description'],
        'amenities' => $prop['amenities'],
        'primary_image_url' => $prop['primary_image_url'],
        'status' => $prop['status']
    ]);
    $insertedCount++;
}

echo "Successfully seeded {$insertedCount} Chennai demo rental properties with manager details into database.\n";
