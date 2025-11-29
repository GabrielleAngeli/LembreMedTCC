// Forçar o fuso horário brasileiro
process.env.TZ = 'America/Sao_Paulo';

const functions = require("firebase-functions");
const admin = require("firebase-admin");
admin.initializeApp();

/**
 * Busca o nome do medicamento diretamente da coleção medications no Firestore
 * @param {string} medicationId - ID do medicamento
 * @returns {Promise<string>} Nome do medicamento ou null se não encontrado
 */
async function fetchMedicationName(medicationId) {
    try {
        console.log(`[MED] Buscando medicamento com ID: ${medicationId}`);

        // Buscar diretamente na coleção de medicamentos
        const medicationRef = admin.firestore()
            .collection("medications")
            .doc(medicationId);

        const medicationDoc = await medicationRef.get();

        if (!medicationDoc.exists) {
            console.log(`[MED] Medicamento não encontrado com ID: ${medicationId}`);
            return null;
        }

        const medicationData = medicationDoc.data();

        if (medicationData && medicationData.name) {
            console.log(`[MED] Nome do medicamento encontrado: ${medicationData.name}`);
            return medicationData.name;
        } else {
            console.log(`[MED] Documento existe mas não tem campo 'name': ${JSON.stringify(Object.keys(medicationData))}`);
            return null;
        }
    } catch (error) {
        console.error(`[MED] Erro ao buscar medicamento: ${error.message}`);
        return null;
    }
}

// Função para verificar a data e hora do servidor
exports.getServerTime = functions.https.onRequest((req, res) => {
  // Definir o tipo de conteúdo correto para caracteres UTF-8
  res.setHeader('Content-Type', 'application/json; charset=utf-8');

  const serverTime = new Date();

  const response = {
    utc: serverTime.toISOString(),
    localDate: serverTime.toLocaleDateString('pt-BR'),
    localTime: serverTime.toLocaleTimeString('pt-BR'),
    fullLocal: serverTime.toLocaleString('pt-BR'),
    dayOfWeek: ['domingo', 'segunda', 'terça', 'quarta', 'quinta', 'sexta', 'sábado'][serverTime.getDay()],
    dayOfWeekNumber: serverTime.getDay() + 1, // 1=domingo, 7=sábado
    tomorrow: {
      date: new Date(serverTime.getTime() + 24*60*60*1000).toLocaleDateString('pt-BR'),
      dayOfWeek: ['domingo', 'segunda', 'terça', 'quarta', 'quinta', 'sexta', 'sábado'][(serverTime.getDay() + 1) % 7],
      dayOfWeekNumber: ((serverTime.getDay() + 1) % 7) + 1 // 1=domingo, 7=sábado
    }
  };

  res.status(200).json(response);
});

// Função para converter descrições de dia em texto para números (1=domingo, 7=sábado)
function convertDayTextToNumber(dayText) {
  if (!dayText) return null;

  const dayLower = dayText.toLowerCase().trim();
  console.log(`[DEBUG] Convertendo dia: "${dayText}" (lowercase: "${dayLower}")`);

  if (dayLower.includes("domingo")) {
    console.log(`[DEBUG] "${dayText}" -> 1 (domingo)`);
    return "1";
  }
  if (dayLower.includes("segunda")) {
    console.log(`[DEBUG] "${dayText}" -> 2 (segunda)`);
    return "2";
  }
  if (dayLower.includes("terça") || dayLower.includes("terca")) {
    console.log(`[DEBUG] "${dayText}" -> 3 (terça)`);
    return "3";
  }
  if (dayLower.includes("quarta")) {
    console.log(`[DEBUG] "${dayText}" -> 4 (quarta)`);
    return "4";
  }
  if (dayLower.includes("quinta")) {
    console.log(`[DEBUG] "${dayText}" -> 5 (quinta)`);
    return "5";
  }
  if (dayLower.includes("sexta")) {
    console.log(`[DEBUG] "${dayText}" -> 6 (sexta)`);
    return "6";
  }
  if (dayLower.includes("sábado") || dayLower.includes("sabado")) {
    console.log(`[DEBUG] "${dayText}" -> 7 (sábado)`);
    return "7";
  }

  console.log(`[DEBUG] Não foi possível converter "${dayText}"`);
  return null;
}

// Função principal para criar registros de medicamentos para o dia seguinte
exports.createMedicationRecords = functions.https.onRequest(async (req, res) => {
  // Definir o tipo de conteúdo correto para caracteres UTF-8
  res.setHeader('Content-Type', 'text/plain; charset=utf-8');

  try {
    // Obter a data e hora atuais do servidor
    const now = new Date();
    console.log(`[INFO] Função executada em UTC: ${now.toISOString()}`);
    console.log(`[INFO] Função executada em local: ${now.toLocaleString('pt-BR')}`);
    console.log(`[INFO] Dia da semana hoje: ${now.getDay()} (${['domingo', 'segunda', 'terça', 'quarta', 'quinta', 'sexta', 'sábado'][now.getDay()]})`);

    // Calcular amanhã corretamente (fuso horário Brasil)
    const tomorrowLocal = new Date(now.getFullYear(), now.getMonth(), now.getDate() + 1);
    const tomorrowStr = tomorrowLocal.toLocaleDateString('pt-BR').split('/').reverse().join('-'); // yyyy-mm-dd
    const dayOfWeek = (tomorrowLocal.getDay() + 1).toString(); // 1=domingo, 7=sábado

    console.log(`[INFO] Criando registros para: ${tomorrowStr}`);
    console.log(`[INFO] Dia da semana amanhã: ${tomorrowLocal.getDay()} (${['domingo', 'segunda', 'terça', 'quarta', 'quinta', 'sexta', 'sábado'][tomorrowLocal.getDay()]})`);
    console.log(`[INFO] Número do dia para comparação: ${dayOfWeek}`);

    // Buscar todos os usuários assistidos
    const usersSnapshot = await admin.firestore()
      .collection("users")
      .where("isCaregiver", "==", false)
      .get();

    if (usersSnapshot.empty) {
      const message = "Nenhum usuário assistido encontrado";
      console.log(`[INFO] ${message}`);
      res.status(200).send(message);
      return;
    }

    let totalRecordCount = 0;
    let processedUsers = 0;

    // Para cada assistido
    for (const userDoc of usersSnapshot.docs) {
      const assistedId = userDoc.id;
      const assistedName = userDoc.get("name") || "Assistido";

      console.log(`[INFO] Processando assistido: ${assistedName} (${assistedId})`);
      res.write(`Processando assistido: ${assistedName}\n`);

      // Buscar medicamentos do assistido
      const medsSnapshot = await admin.firestore()
        .collection("users")
        .doc(assistedId)
        .collection("medications")
        .get();

      if (medsSnapshot.empty) {
        console.log(`[INFO] Nenhum medicamento encontrado para ${assistedName}`);
        res.write(`  Nenhum medicamento encontrado\n`);
        processedUsers++;
        continue;
      }

      let processedMeds = 0;

      // Para cada medicamento
      for (const medDoc of medsSnapshot.docs) {
        const medicationId = medDoc.id;
        const medData = medDoc.data();
        const compartment = medData.compartment || {};
        const medName = compartment.medicationName || medData.name || "Medicamento";

        console.log(`[INFO] Processando medicamento: ${medName} (${medicationId})`);
        res.write(`  Processando medicamento: ${medName}\n`);

        // Buscar alarmes do medicamento
        const alarmsSnapshot = await admin.firestore()
          .collection("users")
          .doc(assistedId)
          .collection("medications")
          .doc(medicationId)
          .collection("alarms")
          .get();

        if (alarmsSnapshot.empty) {
          console.log(`[INFO] Nenhum alarme encontrado para ${medName}`);
          res.write(`    Nenhum alarme encontrado\n`);
          processedMeds++;
          continue;
        }

        // Para cada alarme
        for (const alarmDoc of alarmsSnapshot.docs) {
          const alarmId = alarmDoc.id;
          const alarmData = alarmDoc.data();
          const days = alarmData.days || "";

          console.log(`[INFO] Alarme ${alarmId} - dias configurados: "${days}"`);
          res.write(`    Alarme - dias configurados: ${days}\n`);

          // Converter o formato de dias para números
          let daysArray = [];
          if (/^\d+(,\d+)*$/.test(days)) {
            // Se for formato numérico "2,3,5"
            daysArray = days.split(",");
            console.log(`[INFO] Formato numérico detectado, dias: ${daysArray.join(", ")}`);
          } else {
            // Se for formato textual "Todo terça,Toda sexta"
            const dayTexts = days.split(",");
            console.log(`[DEBUG] Dias separados: ${JSON.stringify(dayTexts)}`);

            daysArray = dayTexts
              .map(day => convertDayTextToNumber(day))
              .filter(day => day !== null);

            console.log(`[INFO] Formato textual detectado, dias convertidos: ${daysArray.join(", ")}`);
          }

          // Se o dia de amanhã estiver na lista de dias do alarme
          console.log(`[INFO] Verificando se ${dayOfWeek} está em [${daysArray.join(", ")}]`);
          if (daysArray.includes(dayOfWeek)) {
            console.log(`[INFO] ✓ Alarme programado para amanhã (dia ${dayOfWeek})`);
            res.write(`      ✓ Alarme programado para amanhã\n`);

            const hour = alarmData.hour || 0;
            const minute = alarmData.minute || 0;
            const am = alarmData.am === true;

            // Formatar a hora, considerando AM/PM
            let adjustedHour = hour;
            if (!am && hour < 12) {
              adjustedHour = hour + 12;
            } else if (am && hour === 12) {
              adjustedHour = 0;
            }

            const scheduledTime = `${adjustedHour.toString().padStart(2, "0")}:${minute.toString().padStart(2, "0")}`;

            console.log(`[INFO] Horário programado: ${scheduledTime}`);
            res.write(`      Horário programado: ${scheduledTime}\n`);

            // Criar ID do documento combinando data e alarmId: "2025-11-16_A8btNeX7n89s1GvaQGNU"
            const historyDocId = `${tomorrowStr}_${alarmId}`;

            // Verificar se já existe um registro para este alarme específico amanhã
            const historyRef = admin.firestore()
              .collection("users")
              .doc(assistedId)
              .collection("medications")
              .doc(medicationId)
              .collection("history")
              .doc(historyDocId);

            const historyDoc = await historyRef.get();

            // Se não existir, criar o registro
            if (!historyDoc.exists) {
              await historyRef.set({
                date: tomorrowStr,
                scheduledTime: scheduledTime,
                status: "Missed",  // Status inicial como Missed
                takenTime: null,
                alarmId: alarmId,
                createdAt: admin.firestore.FieldValue.serverTimestamp()
              });

              totalRecordCount++;
              console.log(`[INFO] ✅ Registro criado para ${medName} em ${historyDocId} às ${scheduledTime}`);
              res.write(`      ✅ Registro criado para ${historyDocId} às ${scheduledTime}\n`);
            } else {
              console.log(`[INFO] ⚠️ Registro já existe para ${medName} em ${historyDocId}`);
              res.write(`      ⚠️ Registro já existe para ${historyDocId}\n`);
            }
          } else {
            console.log(`[INFO] ❌ Alarme não programado para amanhã (dia ${dayOfWeek})`);
            res.write(`      ❌ Alarme não programado para amanhã\n`);
          }
        }

        processedMeds++;
      }

      processedUsers++;
    }

    const message = `Processamento concluído. ${totalRecordCount} registros criados para ${processedUsers} usuários.`;
    console.log(`[INFO] ${message}`);
    res.write(`\n${message}`);
    res.end();
  } catch (error) {
    console.error(`[ERROR] ${error}`);
    res.status(500).send(`Erro: ${error.message}`);
  }
});