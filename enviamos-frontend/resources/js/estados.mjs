export default class Estados {
  static #table
  static #modal
  static #form
  static #page
  static #tiposEstados = []
  static #tipoEnvio
  static #nroGuia

  static async init() {
    Estados.#tiposEstados = (await Helpers.fetchJSON(`${urlAPI}/envio/estados`)).data
    Estados.#form = await Helpers.fetchText('./resources/html/formEstados.html')
    try {
      // Cargar el HTML del archivo
      Estados.#page = await Helpers.fetchText('./resources/html/estados.html')
      document.querySelector('main').innerHTML = Estados.#page

      const updateDateTime = () => {
        const now = DateTime.now()
        document.querySelector('#fechaHora').value = now.toFormat('yyyy-MM-dd HH:mm:ss')
      }
      updateDateTime()

      setInterval(updateDateTime, 1000)

      setInterval(() => {
        document.querySelector('#fechaHora').value = DateTime.now().toFormat('yyyy-MM-dd HH:mm')
      }, 60000)

      document.querySelector(`#consultar`).addEventListener(`click`, async e => {
        Estados.#tipoEnvio = document.querySelector(`#tipoEnvio`).value

        Estados.#nroGuia = document.querySelector(`#nroGuia`).value
        const response = await Helpers.fetchJSON(`${urlAPI}/${Estados.#tipoEnvio}/id/${Estados.#nroGuia}`)

        if (response.message != 'ok') {
          document.querySelector(`#table-container`).style.display = 'none'
          document.querySelector(`#div-tabla`).style.display = 'none'
          if (Estados.#tipoEnvio === 'error') {
            Toast.show({ title: 'Tipo Envio', message: 'Ingrese un tipo de envio valido', mode: 'warning', error: e })
          } else if (Estados.#nroGuia === '') {
            document.querySelector(`#table-container`).style.display = 'none'
            document.querySelector(`#div-tabla`).style.display = 'none'
            Toast.show({ title: 'Tipo Envio', message: 'Ingrese un número de guia valido', mode: 'warning', error: e })
          } else {
            document.querySelector(`#div-tabla`).style.display = ''
            document.querySelector(`#info-tabla`).style.display = ''
            document.querySelector(`#info-tabla`).innerHTML = `
                <h5><strong>Información de Envio</strong></h5>
                <div class="alert alert-light" rol="alert">
                <h6 class="alert-heading"><strong>Busqueda Fallida</strong></h6>
                <p>${response.message}</p>
                </div>`
          }
        } else {
          document.querySelector(`#table-container`).style.display = ''
          document.querySelector(`#div-tabla`).style.display = ''
          document.querySelector(`#info-tabla`).innerHTML = `
                <h5><strong>Información de Envio</strong></h5>
                <span>
                Remitente: ${response.data.remitente.nombre} - ${response.data.remitente.direccion} - ${response.data.remitente.ciudad}<br>
                Destinatario: ${response.data.destinatario.nombre} - ${response.data.destinatario.direccion} - ${response.data.destinatario.ciudad}<br>
                Dice contener: ${response.data.contenido}<br>
                Valor de envio: ${response.data.costo}
                </span>`
          if (Estados.#table) {
            Estados.#table.destroy()
            Estados.#table = null
          }
          Estados.#table = new Tabulator('#table-container', {
            height: tableHeight, // establecer la altura para habilitar el DOM virtual y mejorar la velocidad de procesamiento
            data: response.data.estados,
            layout: 'fitData', // ajustar columnas al ancho disponible. También fitData|fitDataFill|fitDataStretch|fitDataTable|fitColumns
            columns: [
              // definir las columnas de la tabla, para tipos datetime se utiliza formatDateTime definido en index.mjs
              { formatter: deleteRowButton, width: '6%', hozAlign: 'center', cellClick: Estados.#deleteRowClick },
              {
                title: 'Estados',
                field: 'estado',
                width: '47%',
                formatter: function (cell) {
                  const lista = cell.getValue()
                  const estado = Estados.#tiposEstados.find(item => item.key === lista)
                  return `${estado.value}`
                },
              },
              { title: 'Fecha y hora actual', field: 'fechaHora', width: '47%', formatter: 'datetime', formatterParams: formatDateTime },
            ],
            responsiveLayout: false, // activado el scroll horizontal, también: ['hide'|true|false]
            columnDefaults: {
              tooltip: true, //show tool tips on cells
            },

            // mostrar al final de la tabla un botón para agregar registros
            footerElement: `<div class='container-fluid d-flex justify-content-end p-0'>${addRowButton}</div>`,
          })
          Estados.#table.on('tableBuilt', () => document.querySelector('#add-row').addEventListener('click', Estados.#addRow))
        }
      })
    } catch (e) {
      Toast.show({ title: 'Estado', message: 'Falló la carga de la información', mode: 'danger', error: e })
    }

    return this
  }

  static #deleteRowClick = async (e, cell) => {
    const estado = cell.getRow().getData()
    const tipoEstado = Estados.#tiposEstados.find(item => item.key === estado.estado)

    const fechaHora = DateTime.fromISO(estado.fechaHora).toFormat('yyyy-MM-dd hh:mm')

    Estados.#modal = new Modal({
      classes: 'col-6 col-sm-6 col-md-6 col-lg-6 col-xl-6',
      title: `<h5>Eliminación de estado</h5>`,
      content: `<span class="text-back dark:text-gray-300">
                        Confirme la eliminacion del estado:<br>
                        ${tipoEstado.value} - ${fechaHora}<br>
                        </span>`,
      buttons: [
        {
          caption: deleteButton,
          classes: 'btn btn-primary me-2',
          action: () => {
            if (tipoEstado.value === 'Entregado' || tipoEstado.value === 'Devuelto' || tipoEstado.value === 'Recibido') {
              Toast.show({ message: `No es posible eliminar un estado ${tipoEstado.value}`, mode: 'danger' })
            } else {
              cell.getRow().delete()
              const estados = Estados.#table.getData()
              Estados.#update(estados)
            }
          },
        },
        { caption: cancelButton, classes: 'btn btn-secondary', action: () => Estados.#modal.remove() },
      ],
    })
    Estados.#modal.show()
  }
  static async #add() {
    try {
      const fechaHora = document.querySelector(`#${Estados.#modal.id} #fechaEstado`).value
      const min = DateTime.now().minus({ hours: 1 }).toFormat('yyyy-MM-dd HH:mm')
      const max = DateTime.now().plus({ hours: 1 }).toFormat('yyyy-MM-dd HH:mm')

      if (fechaHora < min || fechaHora > max) {
        Toast.show({ message: `La fecha debe estar entre ${min} y ${max}`, mode: 'info' })
        return
      }

      const estados = Estados.#table.getData()
      const estado = document.querySelector(`#${Estados.#modal.id} #tipoEstado`).value

      if (!Helpers.okForm('#form-estados', () => Estados.#otherValidations(estados[estados.length - 1].estado, estado))) {
        return
      }

      estados.push({ estado, fechaHora })
      await Estados.#update(estados)
    } catch (e) {
      Toast.show({ message: 'Problemas al añadir el estado', mode: 'danger', error: e })
    }
  }

  static async #addRow() {
    Estados.#modal = new Modal({
      classes: 'col-4 col-sm-6 col-md-4 col-lg-4 col-xl-4"',
      title: `<h5>Ingreso de Estados</h5>`,
      content: Estados.#form,
      buttons: [
        { caption: addButton, classes: 'btn btn-primary me-2', action: () => Estados.#add() },
        { caption: cancelButton, classes: 'btn btn-secondary', action: () => Estados.#modal.close() },
      ],
      doSomething: () => {
        const now = DateTime.now()
        document.querySelector('#form-estados #fechaEstado').value = now.toFormat('yyyy-MM-dd HH:mm')
      },
    })
    Estados.#modal.show()
  }

  static async #update(estados) {
    const url = `${urlAPI}/${Estados.#tipoEnvio}/${Estados.#nroGuia}`
    //Enviar solicitud de actualizacion
    let response = await Helpers.fetchJSON(url, {
      method: 'PATCH',
      body: { estados },
    })
    if (response.message === 'ok') {
      Toast.show({ message: 'Estados actualizados exitosamente' })
      Estados.#table.replaceData(response.data.estados) // Reemplazar los estados en la tabla
      Estados.#modal.remove()
    } else {
      Toast.show({ message: response.message, mode: 'danger', error: response })
    }
  }
  static #otherValidations(estadoActual, estadoNuevo) {
    let actualizar = false
    console.log(estadoNuevo)
    let estadoSiguiente = ''
    if (estadoActual === 'RECIBIDO') {
      estadoSiguiente = 'EN_PREPARACION'
    }
    if (estadoActual === 'EN_PREPARACION') {
      estadoSiguiente = 'ENVIADO'
    }
    if (estadoActual === 'ENVIADO') {
      estadoSiguiente = 'EN_CAMINO'
    }
    if (estadoActual == 'EXTRAVIADO') {
      estadoSiguiente = 'REENVIADO'
    }
    if (estadoActual === 'REENVIADO') {
      estadoSiguiente = 'EN_CAMINO'
    }
    if (estadoActual === 'ENTREGADO') {
      estadoSiguiente = 'DEVUELTO'
    }
    if (estadoActual === 'DEVUELTO') {
      Toast.show({ message: 'No es posible modificar luego de ser Devuelto', mode: 'danger' })
      return false
    }
    if (estadoActual === 'EN_CAMINO') {
      if (!(estadoNuevo === 'EXTRAVIADO' || estadoNuevo === 'ENTREGADO')) {
        Toast.show({ message: 'Asegurese que el siguiente estado sea Extraviado o Entregado', mode: 'warning' })
      } else {
        actualizar = true
      }
    } else {
      if (!(estadoNuevo === estadoSiguiente)) {
        Toast.show({ message: 'Asegurese que el siguiente estado sea ' + estadoSiguiente, mode: 'warning' })
      } else {
        actualizar = true
      }
    }
    return actualizar
  }
}
