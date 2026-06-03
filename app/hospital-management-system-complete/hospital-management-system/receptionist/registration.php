<?php
// ============================================================
// receptionist/registration.php — Register New Patient
// ============================================================
require_once __DIR__ . '/../config/config.php';
Auth::requireRole(['receptionist','admin']);

$pageTitle = 'Patient Registration';

// Today's stats
$todayReg  = Database::fetchOne("SELECT COUNT(*) AS c FROM patients WHERE DATE(created_at)=CURDATE()")['c'];
$totalPats = Database::fetchOne("SELECT COUNT(*) AS c FROM patients")['c'];

require_once __DIR__ . '/../includes/header.php';
?>
<div id="appWrapper">
  <?php require_once __DIR__ . '/../includes/sidebar.php'; ?>
  <div id="mainContent">
    <?php require_once __DIR__ . '/../includes/navbar.php'; ?>
    <main class="main-inner">

      <div class="page-header animate-fade-in-down">
        <div>
          <h1><i class="fa-solid fa-user-plus me-2 text-primary"></i>Patient Registration</h1>
          <nav aria-label="breadcrumb"><ol class="breadcrumb mb-0">
            <li class="breadcrumb-item"><a href="<?= APP_URL ?>/receptionist/dashboard.php">Dashboard</a></li>
            <li class="breadcrumb-item active">Register Patient</li>
          </ol></nav>
        </div>
      </div>

      <div class="row g-3 mb-4">
        <div class="col-6 col-md-4">
          <div class="stat-card card-blue hover-lift"><div class="stat-icon"><i class="fa-solid fa-users"></i></div>
            <div><div class="stat-value" data-counter="<?= $totalPats ?>">0</div><div class="stat-label">Total Patients</div></div>
          </div>
        </div>
        <div class="col-6 col-md-4">
          <div class="stat-card card-green hover-lift"><div class="stat-icon"><i class="fa-solid fa-user-plus"></i></div>
            <div><div class="stat-value" data-counter="<?= $todayReg ?>">0</div><div class="stat-label">Registered Today</div></div>
          </div>
        </div>
        <div class="col-12 col-md-4">
          <div class="card h-100 border-0" style="background:linear-gradient(135deg,rgba(14,165,233,.1),rgba(99,102,241,.1))">
            <div class="card-body d-flex align-items-center gap-3">
              <i class="fa-solid fa-lightbulb fa-2x text-warning"></i>
              <div class="text-sm">All fields marked * are required. A welcome email with login credentials will be sent automatically.</div>
            </div>
          </div>
        </div>
      </div>

      <!-- Registration Form -->
      <div class="card animate-fade-in">
        <div class="card-header fw-700"><i class="fa-solid fa-clipboard me-2 text-primary"></i>New Patient Registration Form</div>
        <div class="card-body">
          <form id="regForm">
            <!-- Step indicator -->
            <div class="d-flex gap-0 mb-4" id="stepIndicator">
              <?php foreach(['Personal Info','Medical Info','Emergency & Insurance','Account Setup'] as $si => $sl): ?>
              <div class="flex-1 text-center step-tab <?= $si===0?'active':'' ?>" data-step="<?= $si ?>" onclick="gotoStep(<?= $si ?>)" style="cursor:pointer;padding:8px;border-bottom:3px solid <?= $si===0?'var(--primary)':'var(--border)' ?>;transition:all .3s">
                <div class="fw-700 text-sm <?= $si===0?'text-primary':'text-muted' ?>"><?= $sl ?></div>
              </div>
              <?php endforeach; ?>
            </div>

            <!-- Step 0: Personal -->
            <div class="step-panel" data-step="0">
              <div class="row g-3">
                <div class="col-12"><h6 class="fw-700 text-primary"><i class="fa-solid fa-user me-2"></i>Personal Information</h6><hr class="my-2"/></div>
                <div class="col-md-6"><label class="form-label">Full Name *</label><input type="text" name="full_name" class="form-control" required placeholder="Patient's full name"/></div>
                <div class="col-md-6"><label class="form-label">Email Address *</label><input type="email" name="email" class="form-control" required/></div>
                <div class="col-md-4"><label class="form-label">Phone *</label><input type="tel" name="phone" class="form-control" required placeholder="+91 XXXXX XXXXX"/></div>
                <div class="col-md-4"><label class="form-label">Date of Birth</label><input type="date" name="dob" class="form-control" max="<?= date('Y-m-d') ?>" onchange="calcAge(this)"/></div>
                <div class="col-md-2"><label class="form-label">Age</label><input type="text" id="ageDisplay" class="form-control" readonly placeholder="Auto"/></div>
                <div class="col-md-2"><label class="form-label">Gender *</label><select name="gender" class="form-select" required><option value="">Select</option><option value="male">Male</option><option value="female">Female</option><option value="other">Other</option></select></div>
                <div class="col-md-3"><label class="form-label">Blood Group</label><select name="blood_group" class="form-select"><option value="">Unknown</option><?php foreach(['A+','A-','B+','B-','AB+','AB-','O+','O-'] as $bg): ?><option value="<?= $bg ?>"><?= $bg ?></option><?php endforeach; ?></select></div>
                <div class="col-12"><label class="form-label">Address</label><textarea name="address" class="form-control" rows="2" placeholder="Full address…"></textarea></div>
                <div class="col-md-4"><label class="form-label">City</label><input type="text" name="city" class="form-control"/></div>
                <div class="col-md-4"><label class="form-label">State</label><input type="text" name="state" class="form-control"/></div>
                <div class="col-md-4"><label class="form-label">PIN Code</label><input type="text" name="pincode" class="form-control"/></div>
              </div>
            </div>

            <!-- Step 1: Medical -->
            <div class="step-panel" data-step="1" style="display:none">
              <div class="row g-3">
                <div class="col-12"><h6 class="fw-700 text-primary"><i class="fa-solid fa-notes-medical me-2"></i>Medical Information</h6><hr class="my-2"/></div>
                <div class="col-md-6"><label class="form-label">Known Allergies</label><textarea name="allergies" class="form-control" rows="3" placeholder="e.g. Penicillin, Aspirin, Peanuts…"></textarea></div>
                <div class="col-md-6"><label class="form-label">Chronic Diseases / Conditions</label><textarea name="chronic_diseases" class="form-control" rows="3" placeholder="e.g. Diabetes Type 2, Hypertension…"></textarea></div>
              </div>
            </div>

            <!-- Step 2: Emergency + Insurance -->
            <div class="step-panel" data-step="2" style="display:none">
              <div class="row g-3">
                <div class="col-12"><h6 class="fw-700 text-primary"><i class="fa-solid fa-phone-volume me-2"></i>Emergency Contact</h6><hr class="my-2"/></div>
                <div class="col-md-4"><label class="form-label">Contact Name</label><input type="text" name="emergency_name" class="form-control"/></div>
                <div class="col-md-4"><label class="form-label">Contact Phone</label><input type="tel" name="emergency_phone" class="form-control"/></div>
                <div class="col-md-4"><label class="form-label">Relation</label><input type="text" name="emergency_relation" class="form-control" placeholder="Spouse / Parent / Sibling"/></div>
                <div class="col-12 mt-2"><h6 class="fw-700 text-primary"><i class="fa-solid fa-shield-halved me-2"></i>Insurance Details</h6><hr class="my-2"/></div>
                <div class="col-md-4"><label class="form-label">Provider</label><input type="text" name="insurance_provider" class="form-control"/></div>
                <div class="col-md-4"><label class="form-label">Policy Number</label><input type="text" name="insurance_number" class="form-control"/></div>
                <div class="col-md-4"><label class="form-label">Expiry Date</label><input type="date" name="insurance_expiry" class="form-control"/></div>
              </div>
            </div>

            <!-- Step 3: Account -->
            <div class="step-panel" data-step="3" style="display:none">
              <div class="row g-3">
                <div class="col-12"><h6 class="fw-700 text-primary"><i class="fa-solid fa-lock me-2"></i>Patient Login Account</h6><hr class="my-2"/></div>
                <div class="col-md-6"><label class="form-label">Password *</label><input type="password" name="password" class="form-control" required minlength="8" placeholder="Min 8 characters"/></div>
                <div class="col-md-6"><label class="form-label">Confirm Password *</label><input type="password" name="confirm_password" class="form-control" required placeholder="Repeat password"/></div>
                <div class="col-12">
                  <div class="alert alert-info d-flex align-items-center gap-2 py-2">
                    <i class="fa-solid fa-circle-info"></i>
                    <small>A unique Patient ID (e.g. PAT-00001) will be generated automatically. The patient can log in using their email and this password.</small>
                  </div>
                </div>
              </div>
            </div>

            <!-- Navigation buttons -->
            <div class="d-flex justify-content-between mt-4">
              <button type="button" class="btn btn-outline-secondary" id="btnPrev" onclick="stepNav(-1)" style="display:none"><i class="fa-solid fa-arrow-left me-2"></i>Back</button>
              <button type="button" class="btn btn-primary ripple-btn ms-auto" id="btnNext" onclick="stepNav(1)">Next <i class="fa-solid fa-arrow-right ms-2"></i></button>
              <button type="button" class="btn btn-success ripple-btn ms-2" id="btnSubmit" style="display:none" onclick="submitRegistration()"><i class="fa-solid fa-user-plus me-2"></i>Register Patient</button>
            </div>
          </form>
        </div>
      </div>

    </main>
  </div>
</div>

<?php
$inlineScript = <<<JS
let currentStep = 0;
const totalSteps = 4;

document.addEventListener('DOMContentLoaded', () => HMS.initCounters());

function calcAge(input) {
  if (!input.value) return;
  const age = Math.floor((new Date()-new Date(input.value))/31557600000);
  document.getElementById('ageDisplay').value = age + ' years';
}

function gotoStep(step) {
  document.querySelectorAll('.step-panel').forEach((p,i) => p.style.display = i===step?'':'none');
  document.querySelectorAll('.step-tab').forEach((t,i) => {
    t.querySelector('div').className = 'fw-700 text-sm ' + (i<=step?'text-primary':'text-muted');
    t.style.borderBottomColor = i===step?'var(--primary)':( i<step?'var(--success)':'var(--border)');
  });
  currentStep = step;
  document.getElementById('btnPrev').style.display   = step===0?'none':'';
  document.getElementById('btnNext').style.display   = step===totalSteps-1?'none':'';
  document.getElementById('btnSubmit').style.display = step===totalSteps-1?'':'none';
}

function stepNav(dir) { gotoStep(Math.max(0, Math.min(totalSteps-1, currentStep+dir))); }

async function submitRegistration() {
  const form = document.getElementById('regForm');
  const pw   = form.querySelector('[name=password]').value;
  const cpw  = form.querySelector('[name=confirm_password]').value;
  if (pw !== cpw) { HMS.toast('Passwords do not match!','danger'); return; }

  const fd  = new FormData(form);
  const res = await HMSAjax.post(APP_URL+'/api/patients.php', fd);
  if (res.success) {
    HMS.toast('Patient registered! ID will be assigned.','success');
    setTimeout(() => window.location.href = APP_URL+'/receptionist/dashboard.php', 1200);
  }
}
JS;
require_once __DIR__ . '/../includes/footer.php';
?>
